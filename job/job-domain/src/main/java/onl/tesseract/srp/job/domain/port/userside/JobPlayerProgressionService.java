package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.exception.NotEnoughTalentPointsException;
import onl.tesseract.srp.job.domain.model.exception.TalentMaxLevelReachedException;
import onl.tesseract.srp.job.domain.model.exception.TalentNotAccessibleException;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgressionId;
import onl.tesseract.srp.job.domain.model.talent.TalentLevel;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;

/**
 * Consulte la progression d'un joueur dans les talents de ses métiers (niveaux, coûts, accès),
 * lui fait acheter des niveaux de talent et les réinitialise.
 */
public class JobPlayerProgressionService {
    private final JobPlayerProgressionRepository jobPlayerProgressionRepository;

    public JobPlayerProgressionService(JobPlayerProgressionRepository jobPlayerProgressionRepository) {
        this.jobPlayerProgressionRepository = jobPlayerProgressionRepository;
    }

    /**
     * Indique si un talent est accessible : il n'a aucun parent, ou le joueur a au moins un niveau
     * dans l'un de ses parents.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     * @param talent   le talent
     * @return {@code true} si le talent est accessible
     */
    public boolean isTalentAccessible(PlayerId playerId, JobName jobName, Talent talent) {
        return getJobProgression(playerId, jobName).isTalentAccessible(talent);
    }

    /**
     * Donne le niveau du joueur dans un talent.
     *
     * @param playerId   le joueur
     * @param job        le métier
     * @param talentName le talent
     * @return le niveau, 0 si le joueur ne l'a jamais acheté
     */
    public TalentLevel getTalentLevel(PlayerId playerId, JobName job, TalentName talentName) {
        return getJobProgression(playerId, job).getTalentLevel(talentName);
    }

    /**
     * Donne le prix en points de talent du prochain niveau d'un talent.
     *
     * @param playerId le joueur
     * @param job      le métier
     * @param talent   le talent
     * @return le prix du niveau suivant
     * @throws IllegalStateException si le talent est déjà à son niveau maximal
     */
    public TalentPoints getTalentCost(PlayerId playerId, JobName job, Talent talent) {
        return talent.getPriceForLevel(getTalentLevel(playerId, job, talent.name()).next());
    }

    /**
     * Indique si le joueur peut acheter maintenant le prochain niveau d'un talent.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     * @param talent   le talent
     * @return {@code true} si le talent n'est pas au maximum, est accessible et si les points couvrent le prix
     */
    public boolean canBuyTalentLevel(PlayerId playerId, JobName jobName, Talent talent) {
        return getJobProgression(playerId, jobName).canBuyTalentLevel(talent);
    }

    /**
     * Donne les points de talent que le joueur peut encore dépenser dans un métier.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     * @return les points de talent disponibles
     */
    public TalentPoints getAvailableTalentPoints(PlayerId playerId, JobName jobName) {
        return getJobProgression(playerId, jobName).getAvailableTalentPoints();
    }

    /**
     * Achète le prochain niveau d'un talent pour le joueur, retire son prix et enregistre la progression.
     *
     * @param playerId le joueur
     * @param jobName  le métier du talent
     * @param talent   le talent
     * @throws TalentMaxLevelReachedException si le talent est déjà à son niveau maximal
     * @throws TalentNotAccessibleException   si aucun de ses parents n'a de niveau
     * @throws NotEnoughTalentPointsException si les points disponibles ne couvrent pas le prix
     */
    public void buyTalentLevel(PlayerId playerId, JobName jobName, Talent talent) {
        PlayerJobProgression progression = getJobProgression(playerId, jobName);
        progression.buyTalentLevel(talent);
        jobPlayerProgressionRepository.save(progression);
    }

    /**
     * Remet à 0 tous les talents du joueur dans un métier, rend tous ses points et enregistre la progression.
     * Le niveau et l'XP sont conservés.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     */
    public void resetTalents(PlayerId playerId, JobName jobName) {
        PlayerJobProgression progression = getJobProgression(playerId, jobName);
        progression.resetTalents();
        jobPlayerProgressionRepository.save(progression);
    }

    /**
     * Progression enregistrée, sinon celle d'un débutant (niveau 1, aucune XP, 1 point de talent, aucun talent).
     */
    private PlayerJobProgression getJobProgression(PlayerId playerId, JobName jobName) {
        return jobPlayerProgressionRepository.findById(new PlayerJobProgressionId(playerId, jobName))
                .orElseGet(() -> new PlayerJobProgression(playerId, jobName));
    }
}
