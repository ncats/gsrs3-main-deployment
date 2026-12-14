package gsrs.ncats.gateway;

// SB 3x OK

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "PUT", "POST", "PATCH", "DELETE", "OPTIONS");
    }

//    private static class EmbeddedTomcatCustomizer implements WebServerFactoryCustomizer<TomcatServletWebServerFactory> {
//        @Override
//        public void customize(TomcatServletWebServerFactory factory) {
//            factory.addConnectorCustomizers((TomcatConnectorCustomizer) connector -> {
//             connector.setProperty("relaxedPathChars", "<>[\\]^`{|}");
//             connector.setProperty("relaxedQueryChars", "<>[\\]^`{|}");
//            });
//        }
//      }
}