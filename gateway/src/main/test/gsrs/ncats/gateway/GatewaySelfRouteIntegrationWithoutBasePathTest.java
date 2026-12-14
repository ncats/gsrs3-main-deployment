
package gsrs.ncats.gateway;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;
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
class GatewaySelfRouteIntegrationWithoutBasePathTest {
    // See the comment in the related "With" test.

    private static final String THE_API_BASE_PATH="";
    private static final String NOT_THE_API_BASE_PATH="/ginas/app";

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

    @Test
    @Timeout(10)
    void gatewayNotServiceInfoRouteForwardsBackToGatewayEndpoint() {
        assertThat(environment.getProperty("api.base.path").equals(THE_API_BASE_PATH));
        assertThat(context.getBeansOfType(GatewayDiagnosticEndpointFilter.class))
                .hasSize(EXPECTED_DIAGNOSTIC_SIZE);

        boolean isNotFoundException = false;
        try {
            ResponseEntity<String> response = rest.getForEntity(
                    "http://localhost:" + PORT +
                            NOT_THE_API_BASE_PATH +
                            "/service-info/api/v1/gateway/routesDumper?fmt=text",
                    String.class
            );
        } catch (HttpClientErrorException.NotFound e) {
            isNotFoundException = true;
        }
        assertThat(isNotFoundException);
    }

    @Test
    @Timeout(10)
    void gatewayNotServiceRouteForwardsBackToGatewayEndpoint() {
        assertThat(environment.getProperty("api.base.path").equals(THE_API_BASE_PATH));
        assertThat(context.getBeansOfType(GatewayDiagnosticEndpointFilter.class))
                .hasSize(EXPECTED_DIAGNOSTIC_SIZE);
        boolean isNotFoundException = false;
        try {

            ResponseEntity<String> response = rest.getForEntity(
                    "http://localhost:" + PORT +
                            NOT_THE_API_BASE_PATH +
                            "/service-info/api/v1/gateway/mappingsDumper?fmt=text",
                    String.class
            );
        } catch (HttpClientErrorException.NotFound e) {
            isNotFoundException = true;
        }
        assertThat(isNotFoundException);
    }

    private static int freePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}