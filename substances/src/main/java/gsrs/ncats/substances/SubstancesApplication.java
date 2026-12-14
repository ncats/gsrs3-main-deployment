package gsrs.ncats.substances;

import  org.springframework.boot.info.BuildProperties;
import  java.util.Properties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.scheduling.annotation.EnableScheduling;

import gsrs.EnableGsrsApi;
import gsrs.EnableGsrsBackup;
import gsrs.EnableGsrsJpaEntities;
import gsrs.EnableGsrsLegacyAuthentication;
import gsrs.EnableGsrsLegacyCache;
import gsrs.EnableGsrsLegacyPayload;
import gsrs.EnableGsrsLegacySequenceSearch;
import gsrs.EnableGsrsLegacyStructureSearch;
import gsrs.EnableGsrsScheduler;
import gsrs.cv.EnableControlledVocabulary;
import ix.core.search.bulk.EnableBulkSearch;

@SpringBootApplication
@EnableGsrsApi(indexValueMakerDetector = EnableGsrsApi.IndexValueMakerDetector.CONF)
@EnableGsrsJpaEntities
@EnableGsrsLegacyAuthentication
@EnableGsrsLegacyCache
@EnableGsrsLegacyPayload
@EnableGsrsLegacySequenceSearch
@EnableGsrsLegacyStructureSearch
@EnableBulkSearch
@EntityScan(basePackages ={"ix","gsrs", "gov.nih.ncats", "gsrs.security"} )
//@EnableJpaRepositories(basePackages ={"ix","gsrs", "gov.nih.ncats"} )
@EnableScheduling
@EnableGsrsScheduler
@EnableGsrsBackup
@EnableControlledVocabulary

//@EnableAsync   //disable asynchronous events for now 11/09/2022. 
                 //Technically this can work okay, but something about the transaction
                 //requirements of the existing listeners can cause issues.



public class SubstancesApplication {
    public static void main(String[] args) {
        SpringApplication.run(SubstancesApplication.class, args);
    }

}
