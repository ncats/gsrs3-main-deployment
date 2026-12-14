package gsrs.ncats.gateway;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = GatewayApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class GatewayFrontendProxyIntegrationTest {

    private static final int FRONTEND_PORT = freePort();
    private static final AtomicReference<Headers> receivedHeaders = new AtomicReference<>();

    private static HttpServer frontendServer;

    @LocalServerPort
    int gatewayPort;

    @DynamicPropertySource
    static void gatewayProperties(DynamicPropertyRegistry registry) {
        String frontendUri = "http://127.0.0.1:" + FRONTEND_PORT;

        registry.add("gsrs.gateway-routing.routes-map.frontend_beta.uri", () -> frontendUri);
        registry.add("gsrs.gateway-routing.routes-map.frontend_ui.uri", () -> frontendUri);
        registry.add("gsrs.gateway-routing.routes-map.root.uri", () -> frontendUri);
        registry.add("gsrs.gateway-routing.routes-map.service_info_frontend.uri", () -> frontendUri);
        registry.add("gsrs.microservice.frontend.api.context.path", () -> "");
        registry.add("gsrs.gateway-routing.bodyless-request-filter.enabled", () -> true);
    }

    @BeforeAll
    static void startFrontendServer() throws IOException {
        frontendServer = HttpServer.create(new InetSocketAddress("127.0.0.1", FRONTEND_PORT), 0);
        frontendServer.createContext("/", exchange -> {
            receivedHeaders.set(exchange.getRequestHeaders());
            byte[] body = "frontend test response".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain");
            exchange.sendResponseHeaders(200, body.length);
            try (var responseBody = exchange.getResponseBody()) {
                responseBody.write(body);
            }
        });
        frontendServer.start();
    }

    @AfterAll
    static void stopFrontendServer() {
        if (frontendServer != null) {
            frontendServer.stop(0);
        }
    }

    @Test
    @Timeout(10)
    void frontendUiRouteDoesNotUseH2cUpgradeWhenProxyingToDevServer() throws Exception {
        HttpURLConnection connection = (HttpURLConnection) URI
                .create("http://localhost:" + gatewayPort + "/ginas/app/ui/")
                .toURL()
                .openConnection();
        connection.setConnectTimeout(2000);
        connection.setReadTimeout(3000);

        assertThat(connection.getResponseCode()).isEqualTo(200);
        assertThat(new String(connection.getInputStream().readAllBytes(), StandardCharsets.UTF_8))
                .isEqualTo("frontend test response");

        Headers headers = receivedHeaders.get();
        assertThat(headers).isNotNull();
        assertThat(headers.getFirst("Upgrade")).isNull();
        assertThat(headers.getFirst("HTTP2-Settings")).isNull();
        assertThat(Optional.ofNullable(headers.getFirst("Connection")).orElse(""))
                .doesNotContainIgnoringCase("upgrade");
    }

    private static int freePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
