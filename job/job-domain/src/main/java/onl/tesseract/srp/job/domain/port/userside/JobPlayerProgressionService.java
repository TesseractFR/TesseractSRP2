package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;

import java.util.Objects;
import java.util.Optional;

/**
 * Consulte la progression d'un joueur dans les talents de ses métiers : niveaux, prix et disponibilité.
 * L'achat passe par {@link JobTalentPurchaseService}.
 */
public class JobPlayerProgressionService {
    private final JobPlayerProgressionRepository jobPlayerProgressionRepository;

    public JobPlayerProgressionService(JobPlayerProgressionRepository jobPlayerProgressionRepository) {
        this.jobPlayerProgressionRepository = Objects.requireNonNull(jobPlayerProgressionRepository);
    }

    /**
     * Indique si les prérequis d'un talent sont remplis : il n'a aucun parent, ou le joueur a au moins un niveau
     * dans chacun de ses parents.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     * @param talent   le talent
     * @return {@code true} si le talent est accessible
     */
    public boolean isTalentAvailable(PlayerId playerId, JobName jobName, Talent talent) {
        return getJobProgression(playerId, jobName).isTalentAvailable(talent);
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
        return getJobProgression(playerId, jobName).getTalentLevel(talentName);
    }

    /**
     * Cherche le prix du prochain niveau d'un talent pour le joueur.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     * @param talent   le talent
     * @return le prix du niveau suivant, ou vide si le joueur a déjà le talent à son niveau maximal
     */
    public Optional<TalentPoints> findNextTalentPrice(PlayerId playerId, JobName jobName, Talent talent) {
        return getJobProgression(playerId, jobName).findNextTalentPrice(talent);
    }

    /**
     * Indique si le joueur peut acheter le prochain niveau d'un talent : prérequis remplis, niveau maximal
     * pas encore atteint et assez de points disponibles.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     * @param talent   le talent
     * @return {@code true} si {@link JobTalentPurchaseService#purchaseTalent} réussirait
     */
    public boolean canPurchaseTalent(PlayerId playerId, JobName jobName, Talent talent) {
        return getJobProgression(playerId, jobName).canPurchaseTalent(talent);
    }

    private PlayerJobProgression getJobProgression(PlayerId playerId, JobName jobName) {
        return jobPlayerProgressionRepository.getPlayerJobProgression(playerId, jobName);
    }
}
