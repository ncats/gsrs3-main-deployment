package gsrs.ncats.gateway;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ServletRequestPathUtils;
import org.springframework.web.util.UrlPathHelper;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
@ConditionalOnProperty(
        prefix = "gsrs.gateway-routing.diagnostic-endpoint-filter",
        name = "enabled",
        havingValue = "true"
)
@Slf4j
public class GatewayDiagnosticEndpointFilter extends OncePerRequestFilter {

    private static final String GATEWAY_SERVICE_INFO_PREFIX = "/service-info/api/v1/gateway";

    private final String apiBasePath;

    public GatewayDiagnosticEndpointFilter(
            @Value("${api.base.path:/ginas/app}") String apiBasePath) {
        this.apiBasePath = normalizeBasePath(apiBasePath);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = pathWithinApplication(request);
        String localGatewayPath = localGatewayPath(path);

        if (localGatewayPath != null && !localGatewayPath.equals(path)) {
            clearCachedRequestPath(request);
            filterChain.doFilter(new PathOverrideRequest(request, localGatewayPath), response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String localGatewayPath(String path) {
        if (isGatewayServiceInfoPath(path)) {
            return path;
        }

        if (!apiBasePath.isBlank() && path.startsWith(apiBasePath + "/")) {
            String strippedPath = path.substring(apiBasePath.length());
            if (isGatewayServiceInfoPath(strippedPath)) {
                return strippedPath;
            }
        }

        return null;
    }

    private static boolean isGatewayServiceInfoPath(String path) {
        return GATEWAY_SERVICE_INFO_PREFIX.equals(path)
                || path.startsWith(GATEWAY_SERVICE_INFO_PREFIX + "/");
    }

    private static String pathWithinApplication(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        String requestUri = request.getRequestURI();
        if (contextPath != null && !contextPath.isBlank() && requestUri.startsWith(contextPath)) {
            return requestUri.substring(contextPath.length());
        }
        return requestUri;
    }

    private static void clearCachedRequestPath(HttpServletRequest request) {
        ServletRequestPathUtils.clearParsedRequestPath(request);
        request.removeAttribute(UrlPathHelper.PATH_ATTRIBUTE);
    }

    private static String normalizeBasePath(String basePath) {
        if (basePath == null || basePath.isBlank() || "/".equals(basePath)) {
            return "";
        }
        String normalized = basePath.startsWith("/") ? basePath : "/" + basePath;
        while (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private static final class PathOverrideRequest extends HttpServletRequestWrapper {

        private final String requestUri;
        private final String servletPath;

        private PathOverrideRequest(HttpServletRequest request, String path) {
            super(request);
            this.servletPath = path;
            this.requestUri = request.getContextPath() + path;
        }

        @Override
        public String getRequestURI() {
            return requestUri;
        }

        @Override
        public StringBuffer getRequestURL() {
            StringBuffer url = new StringBuffer();
            url.append(getScheme()).append("://").append(getServerName());
            int port = getServerPort();
            if (("http".equals(getScheme()) && port != 80) || ("https".equals(getScheme()) && port != 443)) {
                url.append(':').append(port);
            }
            url.append(getRequestURI());
            return url;
        }

        @Override
        public String getServletPath() {
            return servletPath;
        }

        @Override
        public String getPathInfo() {
            return null;
        }
    }
}
