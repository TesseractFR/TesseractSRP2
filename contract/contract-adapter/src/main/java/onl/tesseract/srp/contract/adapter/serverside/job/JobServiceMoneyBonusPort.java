package onl.tesseract.srp.contract.adapter.serverside.job;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.contract.domain.model.contract.ContractClient;
import onl.tesseract.srp.contract.domain.port.serverside.JobMoneyBonusPort;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.TalentBonusValue;
import onl.tesseract.srp.job.domain.port.userside.JobCatalogService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentBonusService;
import org.springframework.stereotype.Component;

/**
 * Lit le taux de bonus d'argent que le joueur tire des talents de son métier, via {@link JobTalentBonusService}.
 * Un matériau que le métier ne récolte pas n'a aucun bonus.
 */
@Component
public class JobServiceMoneyBonusPort implements JobMoneyBonusPort {

    private final JobCatalogService jobCatalogService;
    private final JobTalentBonusService jobTalentBonusService;

    public JobServiceMoneyBonusPort(JobCatalogService jobCatalogService, JobTalentBonusService jobTalentBonusService) {
        this.jobCatalogService = jobCatalogService;
        this.jobTalentBonusService = jobTalentBonusService;
    }

    @Override
    public double getMoneyBonusRate(PlayerId player, ContractClient job, MaterialName material) {
        JobName jobName = new JobName(job.name());
        return jobCatalogService.findLoadedJob(jobName)
                .flatMap(loadedJob -> loadedJob.products().findByName(material.value()))
                .map(item -> jobTalentBonusService.getBonusValue(jobName, player, item, Bonus.MONEY))
                .orElse(TalentBonusValue.ZERO)
                .value();
    }
}
