package gsrs.ncats.gateway;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ServletRequestPathUtils;
import org.springframework.web.util.UrlPathHelper;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class GatewayBasePathStrippingFilter extends OncePerRequestFilter {

    private static final String FRONTEND_BETA_PATH = "/beta";
    private static final String FRONTEND_UI_PATH = "/ui";

    private final boolean enabled;
    private final String basePath;

    public GatewayBasePathStrippingFilter(
        @Value("${gsrs.gateway-routing.strip-incoming-base-path.enabled:true}") boolean enabled,
        @Value("${gsrs.gateway-routing.strip-incoming-base-path.base-path:/ginas/app}") String basePath) {

        this.enabled = enabled;
        this.basePath = normalizeBasePath(basePath);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String pathWithinApplication = pathWithinApplication(request);
        if (!enabled || !shouldStrip(pathWithinApplication, basePath)) {
            filterChain.doFilter(request, response);
            return;
        }

        clearCachedRequestPath(request);
        filterChain.doFilter(new BasePathStrippedRequest(request, stripBasePath(pathWithinApplication, basePath)),
                response);
    }

    static boolean shouldStrip(String path, String basePath) {
        if (basePath == null || basePath.isBlank() || !hasBasePath(path, basePath)) {
            return false;
        }
        return !isFrontendRoute(path, basePath);
    }

    static String stripBasePath(String path, String basePath) {
        if (path.equals(basePath)) {
            return "/";
        }
        return path.substring(basePath.length());
    }

    private static boolean hasBasePath(String path, String basePath) {
        return path.equals(basePath) || path.startsWith(basePath + "/");
    }

    private static boolean isFrontendRoute(String path, String basePath) {
        String betaPath = basePath + FRONTEND_BETA_PATH;
        String uiPath = basePath + FRONTEND_UI_PATH;
        return hasBasePath(path, betaPath) || hasBasePath(path, uiPath);
    }

    private static String normalizeBasePath(String basePath) {
        if (basePath == null || basePath.isBlank() || "/".equals(basePath)) {
            return "";
        }
        log.trace("Normalizing the basePath {}", basePath);
        String normalized = basePath.startsWith("/") ? basePath : "/" + basePath;
        while (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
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

    private static final class BasePathStrippedRequest extends HttpServletRequestWrapper {

        private final String requestUri;
        private final String servletPath;

        private BasePathStrippedRequest(HttpServletRequest request, String strippedPath) {
            super(request);
            this.servletPath = strippedPath;
            this.requestUri = request.getContextPath() + strippedPath;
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
