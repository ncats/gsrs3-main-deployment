package gsrs.ncats.gateway;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.PropertySource;
import  com.github.zeldigas.spring.env.HoconPropertySourceFactory;

@PropertySource(value = "classpath:application.conf", factory = HoconPropertySourceFactory.class)
@SpringBootApplication
public class GatewayApplication {
@Autowired

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @Bean
    public gsrs.config.GsrsServiceInfoEndpointPathConfiguration gsrsServiceInfoEndpointPathConfiguration(){
        return new gsrs.config.GsrsServiceInfoEndpointPathConfiguration();
    }

    @Bean
    public gsrs.config.GatewayConfigurationServiceInfoController gatewayConfigurationServiceInfoController(){
        return new gsrs.config.GatewayConfigurationServiceInfoController();
    }

}
