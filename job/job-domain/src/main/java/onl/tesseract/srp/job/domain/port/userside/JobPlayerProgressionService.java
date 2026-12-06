package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.exception.TalentMaxLevelReachedException;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;

import java.util.Objects;

/**
 * Consulte la progression d'un joueur dans ses métiers : niveau, expérience, points et niveaux de talent.
 * L'achat passe par {@link JobTalentPurchaseService}, le gain d'expérience par {@link JobExperienceService}.
 * <p>
 * Les méthodes {@link #isAvailable}, {@link #getTalentCost}, {@link #canBuyUpgrade},
 * {@link #getAvailableTalentPoints} et {@link #upgradeSkill} servent le menu des talents actuel. Elles seront
 * retirées quand le menu lira {@link #getProgression} et achètera par {@link JobTalentPurchaseService}.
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

    /**
     * Indique si les prérequis d'un talent sont acquis : il n'a aucun parent, ou le joueur a un niveau
     * dans au moins un de ses parents.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     * @param talent   le talent
     * @return {@code true} si le talent est accessible
     */
    public boolean isAvailable(PlayerId playerId, JobName jobName, Talent talent) {
        return getProgression(playerId, jobName).isTalentAvailable(talent);
    }

    /**
     * Donne le prix en points de talent du niveau suivant d'un talent.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     * @param talent   le talent
     * @return le prix du niveau suivant
     * @throws TalentMaxLevelReachedException si le joueur a déjà le talent à son niveau maximal
     */
    public int getTalentCost(PlayerId playerId, JobName jobName, Talent talent) {
        return getProgression(playerId, jobName).findNextTalentPrice(talent)
                .map(TalentPoints::value)
                .orElseThrow(() -> new TalentMaxLevelReachedException(playerId, jobName, talent.name(),
                        talent.maxLevel()));
    }

    /**
     * Indique si le joueur peut acheter le niveau suivant d'un talent : prérequis acquis, niveau maximal
     * pas atteint et points suffisants.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     * @param talent   le talent
     * @return {@code true} si l'achat serait accepté
     */
    public boolean canBuyUpgrade(PlayerId playerId, JobName jobName, Talent talent) {
        return getProgression(playerId, jobName).canPurchaseTalent(talent);
    }

    /**
     * Donne le nombre de points de talent que le joueur peut encore dépenser dans un métier.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     * @return les points de talent disponibles
     */
    public int getAvailableTalentPoints(PlayerId playerId, JobName jobName) {
        return getProgression(playerId, jobName).getAvailableTalentPoints().value();
    }

    /**
     * Améliore un talent du joueur depuis le menu actuel.
     * <p>
     * Pas encore branché : ne fait rien et renvoie toujours {@code false}. L'achat passe par
     * {@link JobTalentPurchaseService#purchaseTalent}.
     *
     * @param playerId le joueur
     * @param talent   le talent
     * @return toujours {@code false}
     */
    @SuppressWarnings("unused")
    public boolean upgradeSkill(PlayerId playerId, Talent talent) {
        return false;
    }
}
