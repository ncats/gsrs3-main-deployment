package gsrs.ncats.gateway;

import java.util.*;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.cloud.gateway.server.mvc.config.FilterProperties;
import org.springframework.cloud.gateway.server.mvc.config.GatewayMvcProperties;
import org.springframework.cloud.gateway.server.mvc.config.PredicateProperties;
import org.springframework.cloud.gateway.server.mvc.config.RouteProperties;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class RouteOrderPostProcessor implements BeanFactoryPostProcessor, EnvironmentAware, Ordered {

    private ConfigurableEnvironment environment;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = (ConfigurableEnvironment) environment;
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        Binder binder = Binder.get(environment);

// Originally,
//        GatewayMvcProperties props = binder
//                .bind("spring.cloud.gateway.server.webmvc", GatewayMvcProperties.class)
//                .orElseGet(() -> binder
//                        .bind("spring.cloud.gateway.mvc", GatewayMvcProperties.class)
//                        .orElse(new GatewayMvcProperties()));


// Because of timing issues and random insertion order issues from Hocon,
// We don't want to use data from these properties
// spring.cloud.gateway.server.webmvc.routes
// spring.cloud.gateway.server.webmvc.routes-map

        GatewayMvcProperties props = binder
                .bind("gsrs.gateway-routing", GatewayMvcProperties.class)
                .orElse(new GatewayMvcProperties());

        List<RouteProperties> routes = new ArrayList<>();

        if (props.getRoutes() != null) {
            routes.addAll(props.getRoutes());
        }

        if (props.getRoutesMap() != null) {
            props.getRoutesMap().forEach((id, route) -> {
                if (!StringUtils.hasText(route.getId())) {
                    route.setId(id);
                }
                routes.add(route);
            });
        }
        List<RouteProperties> enabledRoutes = new ArrayList<>(routes.stream()
                .filter(route -> !isDisabled(route))
                .toList());

        enabledRoutes.sort(Comparator
                .comparingInt(RouteProperties::getOrder)
                .thenComparing(RouteProperties::getId, Comparator.nullsLast(String::compareTo)));

        Map<String, Object> sorted = new LinkedHashMap<>();
        flattenRoutes("spring.cloud.gateway.server.webmvc.routes", enabledRoutes, sorted);

        environment.getPropertySources().addFirst(
                new MapPropertySource("sortedGatewayRoutes", sorted));
    }

    private static void flattenRoutes(String prefix, List<RouteProperties> routes, Map<String, Object> out) {
        for (int i = 0; i < routes.size(); i++) {
            RouteProperties route = routes.get(i);
            String base = prefix + "[" + i + "]";
            out.put(base + ".id", route.getId());
            out.put(base + ".order", route.getOrder());
            out.put(base + ".uri", route.getUri().toString());

            for (int j = 0; j < route.getPredicates().size(); j++) {
                out.put(base + ".predicates[" + j + "]", shortcut(route.getPredicates().get(j)));
            }

            for (int j = 0; j < route.getFilters().size(); j++) {
                out.put(base + ".filters[" + j + "]", shortcut(route.getFilters().get(j)));
            }
        }
    }

    private static String shortcut(PredicateProperties p) {
        return shortcut(p.getName(), p.getArgs());
    }

    private static String shortcut(FilterProperties f) {
        return shortcut(f.getName(), f.getArgs());
    }

    private static boolean isDisabled(RouteProperties route) {
        Map<String, Object> metadata = route.getMetadata();
        return metadata != null && Boolean.parseBoolean(String.valueOf(metadata.get("disabled")));
    }

    private static String shortcut(String name, Map<String, String> args) {
        if (args == null || args.isEmpty()) {
            return name;
        }
        return name + "=" + String.join(",", args.values());
    }
}
