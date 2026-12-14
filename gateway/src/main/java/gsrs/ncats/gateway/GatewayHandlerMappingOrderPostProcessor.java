package gsrs.ncats.gateway;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.function.support.RouterFunctionMapping;

@Component
@ConditionalOnProperty(
        prefix = "gsrs.gateway-routing.local-controller-mappings",
        name = "preferred",
        havingValue = "true",
        matchIfMissing = true
)
public class GatewayHandlerMappingOrderPostProcessor implements BeanPostProcessor {

    /*
     * RequestMappingHandlerMapping uses order 0 by default. Keep gateway router
     * functions after local controllers, but before resource handlers.
     */
    private static final int LOCAL_CONTROLLERS_FIRST_GATEWAY_ROUTER_ORDER = 1;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof RouterFunctionMapping routerFunctionMapping) {
            routerFunctionMapping.setOrder(LOCAL_CONTROLLERS_FIRST_GATEWAY_ROUTER_ORDER);
        }
        return bean;
    }
}
