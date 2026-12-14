package gov.nih.ncats.ssg4m;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
//import org.springframework.data.jpa.repository.config.ComponentScan;

import gov.hhs.gsrs.ssg4.Ssg4DataSourceConfig;
import gov.hhs.gsrs.ssg4.ssg4m.EnableSsg4m;

//import gov.hhs.gsrs.ssg4.DefaultDataSourceConfig;

//import gsrs.EnableGsrsApi;

//import gsrs.EnableGsrsJpaEntities;
//import gsrs.EnableGsrsLegacyAuthentication;
//import gsrs.EnableGsrsLegacyCache;

//import gsrs.EnableGsrsLegacyPayload;
//import gsrs.EnableGsrsBackup;
//import gsrs.EnableGsrsScheduler;
//import gsrs.EnableGsrsLegacySequenceSearch;
//import gsrs.EnableGsrsLegacyStructureSearch;

@EnableSsg4m

//TODO: eventually remove?
//@EnableGsrsLegacySequenceSearch
//@EnableGsrsLegacyStructureSearch

@SpringBootApplication
@EntityScan(basePackages ={"gov.hhs.gsrs"} )
//@EnableJpaRepositories(
//		basePackages = {"gov.hhs.gsrs"}
//)
//@EntityScan(basePackages ={"gov.hhs.gsrs"} )
//@EntityScan(basePackages ={"ix","gsrs", "gov.nih.ncats", "gov.hhs.gsrs"} )
//@ComponentScan("gov.hhs.gsrs")
//@EnableGsrsApi(indexValueMakerDetector = EnableGsrsApi.IndexValueMakerDetector.CONF,
//		additionalDatabaseSourceConfigs= {Ssg4DataSourceConfig.class}
//)

//@EnableGsrsJpaEntities
//@EnableGsrsLegacyAuthentication
//@EnableGsrsLegacyCache
//@EnableGsrsLegacyPayload
//@EnableGsrsScheduler
//@EnableGsrsBackup
//@EnableAsync

public class Ssg4mApplication {


	public static void main(String[] args) {
		SpringApplication.run(Ssg4mApplication.class, args);
	}
	@Bean
	public gsrs.config.GsrsServiceInfoEndpointPathConfiguration gsrsServiceInfoEndpointPathConfiguration(){
		return new gsrs.config.GsrsServiceInfoEndpointPathConfiguration();
	}

	@Bean
	public gsrs.config.BasicServiceInfoController basicServiceInfoController(){
		return new gsrs.config.BasicServiceInfoController();
	}

	@Bean
	public gsrs.config.NoEntityConfigurationServiceInfoController noEntityConfigurationServiceInfoController(){
		return new gsrs.config.NoEntityConfigurationServiceInfoController();
	}
}

