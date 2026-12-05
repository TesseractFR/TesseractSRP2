package onl.tesseract.srp.job.adapter.userside.config;

import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.job.domain.port.userside.JobExperienceService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentPurchaseService;
import onl.tesseract.srp.job.domain.port.serverside.JobRewardPort;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;
import onl.tesseract.srp.job.domain.port.serverside.JobRepository;
import onl.tesseract.srp.job.domain.port.serverside.JobTalentTreeRepository;
import onl.tesseract.srp.job.domain.port.userside.JobPlayerProgressionService;
import onl.tesseract.srp.job.domain.port.userside.JobCatalogService;
import onl.tesseract.srp.job.domain.port.userside.JobHarvestService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentBonusService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentTreeService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JobProvider {

    @Bean
    public JobTalentTreeService jobTalentTreeService(JobTalentTreeRepository jobTalentTreeRepository) {
        return new JobTalentTreeService(jobTalentTreeRepository);
    }

    @Bean
    public JobPlayerProgressionService jobPlayerProgressionService(JobPlayerProgressionRepository jobPlayerProgressionRepository){
        return new JobPlayerProgressionService(jobPlayerProgressionRepository);
    }

    @Bean
    public JobCatalogService jobCatalogService(JobRepository jobRepository) {
        return new JobCatalogService(jobRepository);
    }

    @Bean
    public JobTalentBonusService jobTalentBonusService(JobCatalogService jobCatalogService,
                                                       JobPlayerProgressionService jobPlayerProgressionService) {
        return new JobTalentBonusService(jobCatalogService, jobPlayerProgressionService);
    }

    @Bean
    public JobTalentPurchaseService jobTalentPurchaseService(JobCatalogService jobCatalogService,
                                                             JobPlayerProgressionRepository jobPlayerProgressionRepository,
                                                             EventPublisher eventPublisher) {
        return new JobTalentPurchaseService(jobCatalogService, jobPlayerProgressionRepository, eventPublisher);
    }

    @Bean
    public JobExperienceService jobExperienceService(JobCatalogService jobCatalogService,
                                                     JobPlayerProgressionRepository jobPlayerProgressionRepository,
                                                     EventPublisher eventPublisher) {
        return new JobExperienceService(jobCatalogService, jobPlayerProgressionRepository, eventPublisher);
    }

    @Bean
    public JobHarvestService jobHarvestService(JobCatalogService jobCatalogService,
                                               JobTalentBonusService jobTalentBonusService,
                                               JobRewardPort jobRewardPort) {
        return new JobHarvestService(jobCatalogService, jobTalentBonusService, jobRewardPort);
    }

}
