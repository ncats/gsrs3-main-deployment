package gsrs.ncats.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.cloud.gateway.server.mvc.config.FilterProperties;
import org.springframework.cloud.gateway.server.mvc.config.GatewayMvcProperties;
import org.springframework.cloud.gateway.server.mvc.config.PredicateProperties;
import org.springframework.cloud.gateway.server.mvc.config.RouteProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.function.HandlerFunction;
import org.springframework.web.servlet.function.RequestPredicate;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

// TO DO: work on configuration to enable showing and/or logging output

@RestController
@Slf4j
public class RoutesDumper {

    private static final String GATEWAY_RUNTIME_PREFIX = "spring.cloud.gateway.server.webmvc";
    private static final String GATEWAY_SOURCE_PREFIX = "gsrs.gateway-routing";

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private Environment environment;

    @EventListener(ApplicationReadyEvent.class)
    public void dumpMappingsOnStartup() {
        log.info("Gateway MVC mappings:\n{}", mappingsToText(mvcMappings()));
    }

    @EventListener(ApplicationReadyEvent.class)
    public void dumpRouterFunctions() {
        log.info("Gateway routes: {}", routeDump().toText());
    }

    @GetMapping(
            value = "/service-info/api/v1/gateway/routesDumper",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.TEXT_PLAIN_VALUE}
    )
    public ResponseEntity<?> routesDumper(@RequestParam(defaultValue = "json") String fmt) {
        RouteDump dump = routeDump();
        if ("text".equalsIgnoreCase(fmt)) {
            return ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body(dump.toText());
        }
        return ResponseEntity.ok(dump);
    }

    @GetMapping(
            value = "/service-info/api/v1/gateway/mappingsDumper",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.TEXT_PLAIN_VALUE}
    )
    public ResponseEntity<?> mappingsDumper(@RequestParam(defaultValue = "json") String fmt) {
        List<MvcMappingDump> mappings = mvcMappings();
        if ("text".equalsIgnoreCase(fmt)) {
            return ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body(mappingsToText(mappings));
        }
        return ResponseEntity.ok(mappings);
    }

    private RouteDump routeDump() {
        Map<String, String> runtimeRouterFunctions = runtimeRouterFunctions();
        Map<String, Map<String, Object>> metadataByRouteId = sourceRouteMetadataById();

        List<RouteEntry> entries = runtimeRoutes().stream()
                .map(route -> routeEntry(route, runtimeRouterFunctions.get(route.getId()),
                        metadataByRouteId.getOrDefault(route.getId(), Map.of())))
                .toList();

        return new RouteDump(entries, runtimeRouterFunctions);
    }

    private List<RouteProperties> runtimeRoutes() {
        return collectRoutes(Binder.get(environment)
                .bind(GATEWAY_RUNTIME_PREFIX, GatewayMvcProperties.class)
                .orElse(new GatewayMvcProperties()));
    }

    private Map<String, Map<String, Object>> sourceRouteMetadataById() {
        Map<String, Map<String, Object>> metadataByRouteId = new LinkedHashMap<>();
        collectRoutes(Binder.get(environment)
                .bind(GATEWAY_SOURCE_PREFIX, GatewayMvcProperties.class)
                .orElse(new GatewayMvcProperties()))
                .forEach(route -> metadataByRouteId.put(route.getId(),
                        route.getMetadata() == null ? Map.of() : route.getMetadata()));
        return metadataByRouteId;
    }

    private List<RouteProperties> collectRoutes(GatewayMvcProperties properties) {
        List<RouteProperties> routes = new ArrayList<>();
        if (properties.getRoutes() != null) {
            routes.addAll(properties.getRoutes());
        }
        if (properties.getRoutesMap() != null) {
            properties.getRoutesMap().forEach((id, route) -> {
                if (route.getId() == null || route.getId().isBlank()) {
                    route.setId(id);
                }
                routes.add(route);
            });
        }
        routes.sort(Comparator
                .comparingInt(RouteProperties::getOrder)
                .thenComparing(RouteProperties::getId, Comparator.nullsLast(String::compareTo)));
        return routes;
    }

    private RouteEntry routeEntry(RouteProperties route, String runtimeRouterFunction, Map<String, Object> metadata) {
        List<String> incomingPathTemplates = incomingPathTemplates(route);
        String rewritePathTemplate = rewritePathTemplate(route);
        String pathForwardingTemplate = rewritePathTemplate != null
                ? rewritePathTemplate
                : incomingPathTemplates.stream().findFirst().orElse(null);

        String uri = uriText(route.getUri());
        return new RouteEntry(
                route.getId(),
                route.getOrder(),
                uri,
                incomingPathTemplates,
                rewritePathTemplate,
                forwardedUrlTemplate(uri, pathForwardingTemplate),
                shortcutPredicates(route),
                shortcutFilters(route),
                metadata,
                runtimeRouterFunction
        );
    }

    private List<String> incomingPathTemplates(RouteProperties route) {
        return safePredicates(route).stream()
                .filter(predicate -> "Path".equalsIgnoreCase(predicate.getName()))
                .flatMap(predicate -> orderedArgValues(predicate.getArgs()).stream())
                .filter(Objects::nonNull)
                .toList();
    }

    private String rewritePathTemplate(RouteProperties route) {
        return safeFilters(route).stream()
                .filter(filter -> "SetPath".equalsIgnoreCase(filter.getName()))
                .map(filter -> orderedArgValues(filter.getArgs()).stream().findFirst().orElse(null))
                .filter(Objects::nonNull)
                .reduce((first, second) -> second)
                .orElse(null);
    }

    private List<String> shortcutPredicates(RouteProperties route) {
        return safePredicates(route).stream()
                .map(predicate -> shortcut(predicate.getName(), predicate.getArgs()))
                .toList();
    }

    private List<String> shortcutFilters(RouteProperties route) {
        return safeFilters(route).stream()
                .map(filter -> shortcut(filter.getName(), filter.getArgs()))
                .toList();
    }

    private List<PredicateProperties> safePredicates(RouteProperties route) {
        return route.getPredicates() == null ? List.of() : route.getPredicates();
    }

    private List<FilterProperties> safeFilters(RouteProperties route) {
        return route.getFilters() == null ? List.of() : route.getFilters();
    }

    private String shortcut(String name, Map<String, String> args) {
        List<String> argValues = orderedArgValues(args);
        return argValues.isEmpty() ? name : name + "=" + String.join(",", argValues);
    }

    private List<String> orderedArgValues(Map<String, String> args) {
        if (args == null || args.isEmpty()) {
            return List.of();
        }
        return args.entrySet().stream()
                .sorted(Comparator
                        .comparingInt((Map.Entry<String, String> entry) -> generatedArgIndex(entry.getKey()))
                        .thenComparing(Map.Entry::getKey))
                .map(Map.Entry::getValue)
                .toList();
    }

    private int generatedArgIndex(String key) {
        if (key == null) {
            return Integer.MAX_VALUE;
        }
        int index = key.length() - 1;
        while (index >= 0 && Character.isDigit(key.charAt(index))) {
            index--;
        }
        if (index == key.length() - 1) {
            return Integer.MAX_VALUE;
        }
        return Integer.parseInt(key.substring(index + 1));
    }

    private String uriText(URI uri) {
        return uri == null ? "" : uri.toString();
    }

    private String forwardedUrlTemplate(String uri, String pathTemplate) {
        if (uri == null || uri.isBlank() || pathTemplate == null || pathTemplate.isBlank()) {
            return null;
        }
        String normalizedUri = uri.endsWith("/") ? uri.substring(0, uri.length() - 1) : uri;
        String normalizedPath = pathTemplate.startsWith("/") ? pathTemplate : "/" + pathTemplate;
        return normalizedUri + normalizedPath;
    }

    private Map<String, String> runtimeRouterFunctions() {
        Map<String, RouterFunction> allRouterFunctions = applicationContext.getBeansOfType(RouterFunction.class);
        RouterFunction gatewayCompositeRouterFunction = allRouterFunctions.get("gatewayCompositeRouterFunction");
        if (gatewayCompositeRouterFunction == null) {
            return Map.of();
        }

        AtomicReference<Map<String, RouterFunction>> routerFunctionsRef = new AtomicReference<>();
        gatewayCompositeRouterFunction.accept(new AbstractRouterFunctionsVisitor() {
            @Override
            @SuppressWarnings("unchecked")
            public void attributes(Map<String, Object> attributes) {
                Object value = attributes.get("gatewayRouterFunctions");
                if (value instanceof Map<?, ?>) {
                    routerFunctionsRef.compareAndSet(null, (Map<String, RouterFunction>) value);
                }
            }
        });

        Map<String, RouterFunction> routerFunctions = routerFunctionsRef.get();
        if (routerFunctions == null) {
            return Map.of();
        }

        Map<String, String> routeMap = new TreeMap<>();
        routerFunctions.forEach((id, routerFunction) -> routeMap.put(id, routerFunction.toString()));
        return routeMap;
    }

    private List<MvcMappingDump> mvcMappings() {
        List<MvcMappingDump> mappings = new ArrayList<>();
        applicationContext.getBeansOfType(RequestMappingHandlerMapping.class)
                .forEach((handlerMappingBean, handlerMapping) -> handlerMapping.getHandlerMethods()
                        .forEach((mappingInfo, handlerMethod) -> mappings.add(mvcMapping(
                                handlerMappingBean, mappingInfo, handlerMethod))));

        mappings.sort(Comparator
                .comparing((MvcMappingDump mapping) -> String.join(",", mapping.paths()))
                .thenComparing(MvcMappingDump::handler));
        return mappings;
    }

    private MvcMappingDump mvcMapping(String handlerMappingBean, RequestMappingInfo mappingInfo,
                                      HandlerMethod handlerMethod) {
        return new MvcMappingDump(
                handlerMappingBean,
                mappingPaths(mappingInfo),
                mappingInfo.getMethodsCondition().getMethods().isEmpty()
                        ? List.of("ANY")
                        : mappingInfo.getMethodsCondition().getMethods().stream().map(Enum::name).sorted().toList(),
                mappingInfo.getParamsCondition().toString(),
                mappingInfo.getHeadersCondition().toString(),
                mappingInfo.getConsumesCondition().toString(),
                mappingInfo.getProducesCondition().toString(),
                handlerMethod.getBeanType().getName() + "." + handlerMethod.getMethod().getName() + "()"
        );
    }

    private List<String> mappingPaths(RequestMappingInfo mappingInfo) {
        if (mappingInfo.getPathPatternsCondition() != null) {
            return mappingInfo.getPathPatternsCondition().getPatternValues().stream().sorted().toList();
        }
        if (mappingInfo.getPatternsCondition() != null) {
            return mappingInfo.getPatternsCondition().getPatterns().stream().sorted().toList();
        }
        return List.of();
    }

    private String mappingsToText(List<MvcMappingDump> mappings) {
        StringBuilder sb = new StringBuilder();
        for (MvcMappingDump mapping : mappings) {
            sb.append(String.join(", ", mapping.paths()))
                    .append("  ")
                    .append(mapping.methods())
                    .append("\n")
                    .append("  handler: ").append(mapping.handler()).append("\n")
                    .append("  mapping bean: ").append(mapping.handlerMappingBean()).append("\n");
            appendCondition(sb, "params", mapping.params());
            appendCondition(sb, "headers", mapping.headers());
            appendCondition(sb, "consumes", mapping.consumes());
            appendCondition(sb, "produces", mapping.produces());
            sb.append("\n");
        }
        return sb.toString();
    }

    private void appendCondition(StringBuilder sb, String label, String condition) {
        if (condition != null && !condition.isBlank() && !"[]".equals(condition)) {
            sb.append("  ").append(label).append(": ").append(condition).append("\n");
        }
    }

    public record RouteDump(List<RouteEntry> routes, Map<String, String> runtimeRouterFunctions) {

        public String toText() {
            StringBuilder sb = new StringBuilder();
            for (RouteEntry route : routes) {
                sb.append("[").append(route.order()).append("] ").append(route.id()).append("\n")
                        .append("  match: ").append(route.incomingPathTemplates()).append("\n")
                        .append("  uri: ").append(route.uri()).append("\n")
                        .append("  rewrite: ").append(route.rewritePathTemplate()).append("\n")
                        .append("  forward: ").append(route.forwardedUrlTemplate()).append("\n")
                        .append("  predicates: ").append(route.predicates()).append("\n")
                        .append("  filters: ").append(route.filters()).append("\n");
                if (route.metadata() != null && !route.metadata().isEmpty()) {
                    sb.append("  metadata: ").append(route.metadata()).append("\n");
                }
                if (route.runtimeRouterFunction() != null && !route.runtimeRouterFunction().isBlank()) {
                    sb.append("  runtime: ").append(route.runtimeRouterFunction()).append("\n");
                }
                sb.append("\n");
            }
            return sb.toString();
        }
    }

    public record RouteEntry(
            String id,
            int order,
            String uri,
            List<String> incomingPathTemplates,
            String rewritePathTemplate,
            String forwardedUrlTemplate,
            List<String> predicates,
            List<String> filters,
            Map<String, Object> metadata,
            String runtimeRouterFunction
    ) {
    }

    public record MvcMappingDump(
            String handlerMappingBean,
            List<String> paths,
            List<String> methods,
            String params,
            String headers,
            String consumes,
            String produces,
            String handler
    ) {
    }

    static abstract class AbstractRouterFunctionsVisitor implements RouterFunctions.Visitor {
        @Override
        public void startNested(RequestPredicate predicate) { }

        @Override
        public void endNested(RequestPredicate predicate) { }

        @Override
        public void route(RequestPredicate predicate, HandlerFunction<?> handlerFunction) { }

        @Override
        public void resources(Function<ServerRequest, Optional<Resource>> lookupFunction) { }

        @Override
        public void attributes(Map<String, Object> attributes) { }

        @Override
        public void unknown(RouterFunction<?> routerFunction) { }
    }
}
