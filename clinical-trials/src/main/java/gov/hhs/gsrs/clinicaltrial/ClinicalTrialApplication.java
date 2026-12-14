package gov.hhs.gsrs.clinicaltrial;

import gov.hhs.gsrs.clinicaltrial.us.EnableClinicalTrialUS;
import gov.hhs.gsrs.clinicaltrial.europe.EnableClinicalTrialEurope;
import gsrs.*;
import ix.core.search.bulk.EnableBulkSearch;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;

@EnableClinicalTrialUS
@EnableClinicalTrialEurope
@SpringBootApplication
@EntityScan(basePackages ={"ix","gsrs", "gov.nih.ncats", "gov.hhs.gsrs.clinicaltrial"} )
@EnableGsrsApi(
		indexValueMakerDetector = EnableGsrsApi.IndexValueMakerDetector.CONF,
		additionalDatabaseSourceConfigs = {ClinicalTrialDataSourceConfig.class}
)
@EnableGsrsJpaEntities
@EnableGsrsLegacyAuthentication
@EnableGsrsLegacyCache
@EnableGsrsLegacyPayload
@EnableBulkSearch
@EnableGsrsScheduler
@EnableGsrsBackup

public class ClinicalTrialApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClinicalTrialApplication.class, args);
	}
}


