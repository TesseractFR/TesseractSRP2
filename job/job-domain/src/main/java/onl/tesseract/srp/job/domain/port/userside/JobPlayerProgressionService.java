package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;

import java.util.Objects;

/**
 * Consulte la progression d'un joueur dans ses métiers : niveau, expérience, points et niveaux de talent.
 * L'achat passe par {@link JobTalentPurchaseService}, le gain d'expérience par {@link JobExperienceService}.
 */
public class JobPlayerProgressionService {
    private final JobPlayerProgressionRepository jobPlayerProgressionRepository;

    public JobPlayerProgressionService(JobPlayerProgressionRepository jobPlayerProgressionRepository) {
        this.jobPlayerProgressionRepository = Objects.requireNonNull(jobPlayerProgressionRepository);
    }

    /**
     * Donne la progression du joueur dans un métier, pour l'afficher. La modifier n'a aucun effet : elle n'est
     * enregistrée que par les services d'achat et d'expérience.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     * @return la progression enregistrée, ou la progression de départ si le joueur n'en a pas
     */
    public PlayerJobProgression getProgression(PlayerId playerId, JobName jobName) {
        return jobPlayerProgressionRepository.getPlayerJobProgression(playerId, jobName);
    }

    /**
     * Donne le niveau du joueur dans un talent.
     *
     * @param playerId   le joueur
     * @param jobName    le métier
     * @param talentName le talent
     * @return le niveau, 0 si le joueur ne l'a jamais acheté
     */
    public int getTalentLevel(PlayerId playerId, JobName jobName, TalentName talentName) {
        return getProgression(playerId, jobName).getTalentLevel(talentName);
    }
}
