package gsrs.ncats.gateway;

import gsrs.config.GsrsServiceInfoEndpointPathConfiguration;
import gsrs.config.ServiceInfoEndpointPathConfig;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class GatewayBasicServiceInfoController {
    /*
    This controller provides endpoints to the gateway service since the gateway does not import
    the gsrs-spring-starter. The gateway can not use the BasicServiceInfoController found
    in the repo "gsrs-services-common" due to practical complication with routing.
    Essentially the wildcard placeholder causes confusion and misinformation when the
    origin of the request is the gateway.  Try to keep the two sources consistent with
    each other nevertheless.
    */
    private static final MediaType JSON_MEDIA_TYPE = MediaType.valueOf(MediaType.APPLICATION_JSON_VALUE);

    private static final String NO_DATA_MESSAGE = "{\"message\": \"A null or empty value was returned, or an error occurred. "
            + "This can happen if configs have not yet been populated or if there are no config objects corresponding to "
            + "the serviceContext (and/or entityContext) provided. In some cases, API actions trigger the population of "
            + "the data into cached suppliers or autowired values. These values are null or empty until populated. "
            + "In other cases, data is populated when the service starts. See the doc: 'How Configuration Works' "
            + "for some more detail.\"}";

    private final GsrsServiceInfoEndpointPathConfiguration endpointPathConfiguration;

    public GatewayBasicServiceInfoController(
            GsrsServiceInfoEndpointPathConfiguration endpointPathConfiguration) {
        this.endpointPathConfiguration = endpointPathConfiguration;
    }

    @GetMapping("/service-info/api/v1/gateway/@extensionConfigsInfoPaths")
    public ResponseEntity<?> extensionConfigsInfoPaths() {
        List<ServiceInfoEndpointPathConfig> endpoints = null;
        boolean error = false;
        try {
            endpoints = endpointPathConfiguration.getEndpointsList();
        } catch (Throwable e) {
            error = true;
        }

        if (error || endpoints == null || endpoints.isEmpty()) {
            return ResponseEntity.status(HttpStatus.OK).contentType(JSON_MEDIA_TYPE).body(NO_DATA_MESSAGE);
        }

        Map<String, List<? extends ServiceInfoEndpointPathConfig>> body = new HashMap<>();
        body.put("endpoints", endpoints);
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }
}
