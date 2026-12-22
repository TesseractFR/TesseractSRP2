package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.world.WorldName;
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

    public static final double BASE_QUALITY_CHANCE = 0.05;
    private final Random random;
    private final JobCatalogService jobCatalogService;
    private final JobTalentBonusService jobTalentBonusService;
    private final JobRewardPort jobRewardPort;
    private final JobExperienceService jobExperienceService;

    public JobHarvestService(JobCatalogService jobCatalogService,
                             JobTalentBonusService jobTalentBonusService,
                             JobRewardPort jobRewardPort,
                             JobExperienceService jobExperienceService,
                             Random random) {
        this.jobCatalogService = jobCatalogService;
        this.jobTalentBonusService = jobTalentBonusService;
        this.jobRewardPort = jobRewardPort;
        this.jobExperienceService = jobExperienceService;
        this.random = random;
    }

    /**
     * Traite l'exploitation d'une source pour chacun des métiers qui l'exploitent : chacun tire son propre butin
     * et rapporte son XP dans son métier. Pour un métier, chaque sortie fait l'objet d'un tirage
     * de chance de butin, puis l'objet obtenu reçoit une qualité tirée selon le bonus de qualité et tombe au sol.
     * Chaque objet obtenu rapporte son XP fixe, multipliée par le bonus d'XP du joueur sur cet objet.
     * Une source nulle, inconnue, sans sortie ou hors d'un monde ressource est ignorée.
     *
     * @param playerId   le joueur
     * @param source     la source frappée
     * @param coordinate la position où le butin tombe
     */
    public void process(PlayerId playerId, Source source, Coordinate coordinate) {
        if (source == null || !JobSourcePlacementService.isResourceWorld(new WorldName(coordinate.chunkCoord().world()))) {
            return;
        }
        jobCatalogService.findJobsBySource(source).forEach(job -> harvest(playerId, source, coordinate, job));
    }

    /**
     * Tire une qualité : elle part de {@link Quality#POOR} et monte d'un rang à chaque tirage réussi,
     * jusqu'à {@link Quality#EXCEPTIONAL}. Chaque tirage réussit avec une chance de {@link #BASE_QUALITY_CHANCE}
     * (5 %, la même pour tous les items) plus le bonus de qualité.
     *
     * @param bonusValue la somme des bonus de qualité du joueur sur l'item
     * @return la qualité obtenue
     */
    public Quality getQuality(TalentBonusValue bonusValue) {
        Quality quality = Quality.POOR;
        while (quality.isAtMost(Quality.VERY_GOOD)
                && random.nextDouble() < (bonusValue.value()+ BASE_QUALITY_CHANCE)) {
            quality = quality.next();
        }
        return quality;
    }

    private void harvest(PlayerId playerId, Source source, Coordinate coordinate, Job job) {
        XPAmount experience = XPAmount.ZERO;
        for (Material output : job.sources().getOutputItems(source)) {
            TalentBonusValue lootChance = jobTalentBonusService.getBonusValue(job.jobName(), playerId, output, Bonus.LOOT_CHANCE);
            if (random.nextDouble() < lootChance.value()) {
                TalentBonusValue qualityBonus = jobTalentBonusService.getBonusValue(job.jobName(), playerId, output, Bonus.QUALITY);
                jobRewardPort.dropItem(output, getQuality(qualityBonus), coordinate);
                TalentBonusValue experienceBonus = jobTalentBonusService.getBonusValue(job.jobName(), playerId, output, Bonus.XP);
                experience = experience.add(output.xp().multiply(experienceBonus.toMultiplier()));
            }
        }
        if (experience.value() > 0) {
            jobExperienceService.gainExperience(playerId, job.jobName(), experience);
        }
    }
}
