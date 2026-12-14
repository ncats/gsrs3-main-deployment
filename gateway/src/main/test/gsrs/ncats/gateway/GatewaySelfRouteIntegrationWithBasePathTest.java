
package gsrs.ncats.gateway;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.ServerSocket;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = GatewayApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT
)
class GatewaySelfRouteIntegrationWithBasePathTest {

    /*
     In real life application, these tests may mislead us to think things
     work when there is actually hanging in certain circumstances.
     The diagnostic endpoint filter and stripping filter may be needed to
     prevent hanging. The tests are a good first cut; supplement with manual
     testing to see if the deployment works. We should also investigate
     whether the hanging has a cause that can be addressed through less
     complex means.
    */

    private static final String THE_API_BASE_PATH="";
    private static final boolean STRIP_BASE_PATH_ENABLED=false;
    private static final boolean DIAGNOSTIC_ENDPOINT_FILTER_ENABLED=false;
    private static final int EXPECTED_DIAGNOSTIC_SIZE = 0;


    @Autowired
    ApplicationContext context;

    @Autowired
    Environment environment;

    private static final int PORT = freePort();

    private final RestTemplate rest = new RestTemplateBuilder()
            .connectTimeout(Duration.ofSeconds(2))
            .readTimeout(Duration.ofSeconds(3))
            .build();

    @DynamicPropertySource
    static void gatewayProperties(DynamicPropertyRegistry registry) {
        registry.add("api.base.path", () -> THE_API_BASE_PATH);
        String self = "http://localhost:" + PORT;
        registry.add("server.port", () -> PORT);
        registry.add("gsrs.gateway-routing.strip-incoming-base-path.enabled", () -> STRIP_BASE_PATH_ENABLED);
        registry.add("gsrs.gateway-routing.diagnostic-endpoint-filter.enabled", () -> DIAGNOSTIC_ENDPOINT_FILTER_ENABLED);
    }

    @Test
    @Timeout(10)
    void gatewayServiceInfoRouteForwardsBackToGatewayEndpoint() {

        assertThat(environment.getProperty("api.base.path").equals(THE_API_BASE_PATH));
        assertThat(context.getBeansOfType(GatewayDiagnosticEndpointFilter.class))
                .hasSize(EXPECTED_DIAGNOSTIC_SIZE);

        ResponseEntity<String> response = rest.getForEntity(
                "http://localhost:" + PORT +
                        THE_API_BASE_PATH + "/service-info/api/v1/gateway/routesDumper?fmt=text",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .contains("clinical_trials_us")
                .contains(THE_API_BASE_PATH + "/api/v1/clinicaltrialsus{remainder}");
    }

    @Test
    @Timeout(10)
    void gatewayServiceRouteForwardsBackToGatewayEndpoint() {
        assertThat(environment.getProperty("api.base.path").equals(THE_API_BASE_PATH));
        assertThat(context.getBeansOfType(GatewayDiagnosticEndpointFilter.class))
                .hasSize(EXPECTED_DIAGNOSTIC_SIZE);

        ResponseEntity<String> response = rest.getForEntity(
                "http://localhost:" + PORT +
                        THE_API_BASE_PATH + "/service-info/api/v1/gateway/mappingsDumper?fmt=text",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .contains("/service-info/api/v1/gateway/mappingsDumper");
    }

    private static int freePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}