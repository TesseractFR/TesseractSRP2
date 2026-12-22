package onl.tesseract.srp.job.adapter.userside.config;

import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.job.domain.port.serverside.ExperienceCurveRepository;
import onl.tesseract.srp.job.domain.port.serverside.JobRewardPort;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;
import onl.tesseract.srp.job.domain.port.serverside.JobRepository;
import onl.tesseract.srp.job.domain.port.serverside.JobTalentTreeRepository;
import onl.tesseract.srp.job.domain.port.userside.JobPlayerProgressionService;
import onl.tesseract.srp.job.domain.port.userside.JobCatalogService;
import onl.tesseract.srp.job.domain.port.userside.JobExperienceService;
import onl.tesseract.srp.job.domain.port.userside.JobHarvestService;
import onl.tesseract.srp.job.domain.port.userside.JobMilkingService;
import onl.tesseract.srp.job.domain.port.userside.JobSourcePlacementService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentBonusService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentTreeService;
import onl.tesseract.lib.service.ServiceContainer;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.Random;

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

    /** Rend le catalogue accessible aux arguments de commande, que Spring n'instancie pas. */
    @Bean
    public SmartInitializingSingleton registerJobCatalogService(JobCatalogService jobCatalogService) {
        return () -> ServiceContainer.getInstance().registerService(JobCatalogService.class, jobCatalogService);
    }

    @Bean
    public JobTalentBonusService jobTalentBonusService(JobCatalogService jobCatalogService,
                                                       JobPlayerProgressionService jobPlayerProgressionService) {
        return new JobTalentBonusService(jobCatalogService, jobPlayerProgressionService);
    }

    @Bean
    public JobExperienceService jobExperienceService(JobPlayerProgressionRepository jobPlayerProgressionRepository,
                                                     ExperienceCurveRepository experienceCurveRepository,
                                                     EventPublisher eventPublisher) {
        return new JobExperienceService(jobPlayerProgressionRepository, experienceCurveRepository, eventPublisher);
    }

    @Bean
    public JobHarvestService jobHarvestService(JobCatalogService jobCatalogService,
                                               JobTalentBonusService jobTalentBonusService,
                                               JobRewardPort jobRewardPort,
                                               JobExperienceService jobExperienceService,
                                               Random random) {
        return new JobHarvestService(jobCatalogService, jobTalentBonusService, jobRewardPort, jobExperienceService,
                random);
    }

    @Bean
    public JobMilkingService jobMilkingService(JobHarvestService jobHarvestService) {
        return new JobMilkingService(jobHarvestService, Clock.systemUTC());
    }

    @Bean
    public JobSourcePlacementService jobSourcePlacementService(JobCatalogService jobCatalogService) {
        return new JobSourcePlacementService(jobCatalogService);
    }

}
