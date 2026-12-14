package gsrs.ncats.gateway;

import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.time.Duration;

@Configuration
public class GatewayRestClientConfiguration {

    @Bean
    ClientHttpRequestFactory gatewayClientHttpRequestFactory() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(60));
        return requestFactory;
    }

    @Bean
    RestClientCustomizer simpleClientHttpRequestFactoryCustomizer(ClientHttpRequestFactory requestFactory) {
        return builder -> builder.requestFactory(requestFactory);
    }
}
