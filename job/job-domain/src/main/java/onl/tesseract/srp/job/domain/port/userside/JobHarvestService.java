package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.Material;
import onl.tesseract.srp.job.domain.model.progression.XPAmount;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.TalentBonusValue;
import onl.tesseract.srp.job.domain.port.serverside.JobRewardPort;

import java.util.Random;

/** Attribue au joueur les objets obtenus en exploitant une source de métier, et l'XP qu'ils rapportent. */
public class JobHarvestService {

    private final Random random = new Random();
    private final JobCatalogService jobCatalogService;
    private final JobTalentBonusService jobTalentBonusService;
    private final JobRewardPort jobRewardPort;
    private final JobExperienceService jobExperienceService;

    public JobHarvestService(JobCatalogService jobCatalogService,
                             JobTalentBonusService jobTalentBonusService,
                             JobRewardPort jobRewardPort,
                             JobExperienceService jobExperienceService) {
        this.jobCatalogService = jobCatalogService;
        this.jobTalentBonusService = jobTalentBonusService;
        this.jobRewardPort = jobRewardPort;
        this.jobExperienceService = jobExperienceService;
    }

    /**
     * Traite l'exploitation d'une source pour chacun des métiers qui l'exploitent : chacun tire son propre butin
     * et rapporte son XP dans son métier. Pour un métier, chaque sortie fait l'objet d'un tirage
     * de chance de butin, puis l'objet obtenu reçoit une qualité tirée selon le bonus de qualité.
     * Chaque objet obtenu rapporte son XP fixe, multipliée par le bonus d'XP du joueur sur cet objet.
     * Une source nulle, inconnue ou sans sortie est ignorée.
     *
     * @param playerId le joueur
     * @param source   la source frappée
     */
    public void process(PlayerId playerId, Source source) {
        if (source == null) {
            return;
        }
        jobCatalogService.findAllJobsBySource(source).forEach(job -> harvest(playerId, source, job));
    }

    /**
     * Tire une qualité : elle part de {@link Quality#POOR} et monte d'un rang à chaque tirage réussi,
     * jusqu'à {@link Quality#EXCEPTIONAL}.
     *
     * @param bonusValue la probabilité de réussite de chaque tirage
     * @return la qualité obtenue
     */
    public Quality getQuality(TalentBonusValue bonusValue) {
        Quality quality = Quality.POOR;
        while (quality.ordinal() < Quality.EXCEPTIONAL.ordinal() && random.nextDouble() < bonusValue.value()) {
            quality = quality.next();
        }
        return quality;
    }

    private void harvest(PlayerId playerId, Source source, Job job) {
        XPAmount experience = XPAmount.ZERO;
        for (Material output : job.sources().getOutputItems(source)) {
            TalentBonusValue lootChance = jobTalentBonusService.getBonusValue(job.jobName(), playerId, output, Bonus.LOOT_CHANCE);
            if (random.nextDouble() < lootChance.value()) {
                TalentBonusValue qualityBonus = jobTalentBonusService.getBonusValue(job.jobName(), playerId, output, Bonus.QUALITY);
                jobRewardPort.giveItem(playerId, output, 1, getQuality(qualityBonus));
                TalentBonusValue experienceBonus = jobTalentBonusService.getBonusValue(job.jobName(), playerId, output, Bonus.XP);
                experience = experience.add(output.xp().multiply(experienceBonus.toMultiplier()));
            }
        }
        if (experience.value() > 0) {
            jobExperienceService.gainExperience(playerId, job.jobName(), experience);
        }
    }
}
