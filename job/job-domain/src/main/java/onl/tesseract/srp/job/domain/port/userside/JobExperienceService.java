package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.progression.XPAmount;
import onl.tesseract.srp.job.domain.port.serverside.ExperienceCurveRepository;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;

/**
 * Fait gagner de l'XP de métier à un joueur, avec passage de niveau automatique.
 */
public class JobExperienceService {

    private final JobPlayerProgressionRepository jobPlayerProgressionRepository;
    private final ExperienceCurveRepository experienceCurveRepository;

    public JobExperienceService(JobPlayerProgressionRepository jobPlayerProgressionRepository,
                                ExperienceCurveRepository experienceCurveRepository) {
        this.jobPlayerProgressionRepository = jobPlayerProgressionRepository;
        this.experienceCurveRepository = experienceCurveRepository;
    }

    /**
     * Ajoute de l'XP au joueur dans un métier, passe les niveaux atteints selon la courbe commune
     * et enregistre la progression.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     * @param amount   l'XP gagnée, bonus d'XP déjà appliqués
     * @return le nombre de niveaux passés, 0 si aucun
     */
    public int gainExperience(PlayerId playerId, JobName jobName, XPAmount amount) {
        if(amount.isZero())return 0;
        PlayerJobProgression progression = jobPlayerProgressionRepository.getPlayerJobProgression(playerId, jobName);
        int levelsGained = progression.gainExperience(amount, experienceCurveRepository.getExperienceCurve());
        jobPlayerProgressionRepository.save(playerId, progression);
        return levelsGained;
    }
}
