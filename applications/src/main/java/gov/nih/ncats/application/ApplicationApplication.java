package gov.nih.ncats.application;

import ix.core.search.bulk.EnableBulkSearch;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.scheduling.annotation.EnableScheduling;

import gov.hhs.gsrs.application.ApplicationDataSourceConfig;
import gov.hhs.gsrs.application.application.EnableApplication;
import gov.hhs.gsrs.application.applicationall.EnableApplicationAll;
import gov.hhs.gsrs.application.applicationdarrts.EnableDarrtsApplications;
import gov.hhs.gsrs.application.searchcount.EnableSearchCount;
import gsrs.EnableGsrsApi;
import gsrs.EnableGsrsBackup;
import gsrs.EnableGsrsJpaEntities;
import gsrs.EnableGsrsLegacyAuthentication;
import gsrs.EnableGsrsLegacyCache;
import gsrs.EnableGsrsLegacyPayload;
import gsrs.EnableGsrsLegacySequenceSearch;
import gsrs.EnableGsrsLegacyStructureSearch;
import gsrs.EnableGsrsScheduler;


@EnableSearchCount
@EnableApplication
@EnableApplicationAll

//TODO: This may be an issue, and we may need to refactor to make less
// explicit reference to FDA-specific systems.
@EnableDarrtsApplications 

//TODO: eventually remove?
@EnableGsrsLegacySequenceSearch
@EnableGsrsLegacyStructureSearch

@SpringBootApplication
@EntityScan(basePackages ={"ix","gsrs", "gov.nih.ncats", "gov.hhs.gsrs"} )
@EnableGsrsApi(indexValueMakerDetector = EnableGsrsApi.IndexValueMakerDetector.CONF,
		additionalDatabaseSourceConfigs= {ApplicationDataSourceConfig.class}
)
@EnableGsrsJpaEntities
@EnableGsrsLegacyAuthentication
@EnableGsrsLegacyCache
@EnableGsrsLegacyPayload
@EnableGsrsScheduler
@EnableScheduling
@EnableGsrsBackup
@EnableBulkSearch

//@EnableAsync

public class ApplicationApplication {
	// #### Temporary, need a better way to set the Bean associated with TaskExecutor  ... there are 2 beans from spring boot code getting populuated,
	// Not sure which one to use, but this helped make the substances service work without the 2 bean error.
	@Bean
	@Primary
	public SimpleAsyncTaskExecutor getTheExecutor(){
		return new SimpleAsyncTaskExecutor();
	}

	public static void main(String[] args) {
		SpringApplication.run(ApplicationApplication.class, args);
	}
}

