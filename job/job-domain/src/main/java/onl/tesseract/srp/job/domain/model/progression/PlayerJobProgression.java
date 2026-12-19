package onl.tesseract.srp.job.domain.model.progression;

import lombok.Getter;
import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.exception.NotEnoughTalentPointsException;
import onl.tesseract.srp.job.domain.model.exception.TalentMaxLevelReachedException;
import onl.tesseract.srp.job.domain.model.exception.TalentNotAccessibleException;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentLevel;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;

import java.util.HashMap;
import java.util.Map;

/**
 * Progression d'un joueur dans un métier : niveau, XP vers le niveau suivant, points de talent disponibles
 * et niveau de chaque talent.
 * <p>
 * Le joueur commence au niveau 1 avec 1 point de talent, puis gagne 1 point à chaque niveau passé.
 * L'agrégat n'est modifié que par ses méthodes métier.
 */
public final class PlayerJobProgression {

    @Getter
    private final PlayerId playerId;
    @Getter
    private final JobName jobName;
    @Getter
    private JobLevel level;
    @Getter
    private XPAmount experience;
    @Getter
    private TalentPoints availableTalentPoints;
    private final Map<TalentName, TalentLevel> talentLevels;

    /**
     * Crée la progression d'un joueur qui n'a jamais pratiqué le métier.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     */
    public PlayerJobProgression(@NonNull PlayerId playerId, @NonNull JobName jobName) {
        this(playerId, jobName, JobLevel.START, XPAmount.ZERO, TalentPoints.STARTING, Map.of());
    }

    /**
     * Reconstitue une progression enregistrée.
     *
     * @param playerId              le joueur
     * @param jobName               le métier
     * @param level                 le niveau de métier
     * @param experience            l'XP accumulée vers le niveau suivant
     * @param availableTalentPoints les points de talent encore disponibles
     * @param talentLevels          le niveau de chaque talent acheté
     */
    public PlayerJobProgression(@NonNull PlayerId playerId,
                                @NonNull JobName jobName,
                                @NonNull JobLevel level,
                                @NonNull XPAmount experience,
                                @NonNull TalentPoints availableTalentPoints,
                                @NonNull Map<TalentName, TalentLevel> talentLevels) {
        this.playerId = playerId;
        this.jobName = jobName;
        this.level = level;
        this.experience = experience;
        this.availableTalentPoints = availableTalentPoints;
        this.talentLevels = new HashMap<>(talentLevels);
    }

    /**
     * @return l'identifiant de la progression : le joueur et le métier
     */
    public PlayerJobProgressionId getId() {
        return new PlayerJobProgressionId(playerId, jobName);
    }

    /**
     * Ajoute de l'XP et passe automatiquement chaque niveau atteint : le coût du niveau est retiré de l'XP,
     * le surplus est conservé, et chaque niveau passé rapporte 1 point de talent.
     * Au niveau maximal, l'XP n'est plus accumulée.
     *
     * @param amount l'XP gagnée
     * @param curve  la courbe d'XP commune aux métiers
     * @return le nombre de niveaux passés, 0 si aucun
     */
    public int gainExperience(XPAmount amount, ExperienceCurve curve) {
        if (curve.isMaxLevel(level)) {
            return 0;
        }
        experience = experience.add(amount);
        int levelsGained = 0;
        while (!curve.isMaxLevel(level) && experience.isEnough(curve.getCostToReach(level.next()))) {
            experience = experience.subtract(curve.getCostToReach(level.next()));
            level = level.next();
            availableTalentPoints = availableTalentPoints.earn(1);
            levelsGained++;
        }
        if (curve.isMaxLevel(level)) {
            experience = XPAmount.ZERO;
        }
        return levelsGained;
    }

    /**
     * Achète le niveau suivant d'un talent et retire tout de suite son prix des points disponibles.
     *
     * @param talent le talent, qui doit appartenir au métier de cette progression
     * @throws TalentMaxLevelReachedException si le talent est déjà à son niveau maximal
     * @throws TalentNotAccessibleException   si aucun de ses parents n'a de niveau
     * @throws NotEnoughTalentPointsException si les points disponibles ne couvrent pas le prix
     */
    public void buyTalentLevel(Talent talent) {
        TalentLevel nextLevel = getTalentLevel(talent.name()).next();
        if (nextLevel.isGreaterThan(talent.maxLevel())) {
            throw new TalentMaxLevelReachedException(jobName, talent.name());
        }
        if (!isTalentAccessible(talent)) {
            throw new TalentNotAccessibleException(jobName, talent.name());
        }
        TalentPoints price = talent.getPriceForLevel(nextLevel);
        if (!availableTalentPoints.covers(price)) {
            throw new NotEnoughTalentPointsException(jobName, talent.name(), price, availableTalentPoints);
        }
        availableTalentPoints = availableTalentPoints.spend(price);
        talentLevels.put(talent.name(), nextLevel);
    }

    /**
     * Remet tous les talents à 0 et rend tous les points gagnés. Le niveau et l'XP sont conservés.
     */
    public void resetTalents() {
        talentLevels.clear();
        availableTalentPoints = TalentPoints.totalAt(level);
    }

    /**
     * Indique si un talent est accessible : il n'a aucun parent, ou au moins un de ses parents a un niveau.
     *
     * @param talent le talent
     * @return {@code true} si le talent est accessible
     */
    public boolean isTalentAccessible(Talent talent) {
        return talent.parents().isEmpty() ||
                talent.parents()
                        .stream()
                        .anyMatch(parent -> getTalentLevel(parent).isGreaterThan(TalentLevel.ZERO));
    }

    /**
     * Indique si le niveau suivant d'un talent peut être acheté maintenant.
     *
     * @param talent le talent
     * @return {@code true} si le talent n'est pas au maximum, est accessible et si les points couvrent le prix
     */
    public boolean canBuyTalentLevel(Talent talent) {
        TalentLevel nextLevel = getTalentLevel(talent.name()).next();
        return !nextLevel.isGreaterThan(talent.maxLevel())
                && isTalentAccessible(talent)
                && availableTalentPoints.covers(talent.getPriceForLevel(nextLevel));
    }

    /**
     * Donne le niveau du joueur dans un talent.
     *
     * @param talentName le talent
     * @return le niveau, 0 si le talent n'a jamais été acheté
     */
    public TalentLevel getTalentLevel(TalentName talentName) {
        return talentLevels.getOrDefault(talentName, TalentLevel.ZERO);
    }

    /**
     * Donne le total de points de talent gagnés dans ce métier, dépensés ou non.
     *
     * @return 1 au départ, plus 1 par niveau passé
     */
    public TalentPoints getTotalTalentPoints() {
        return TalentPoints.totalAt(level);
    }

    /**
     * Donne le niveau de chaque talent acheté.
     *
     * @return une copie non modifiable, vide si aucun talent n'a été acheté
     */
    public Map<TalentName, TalentLevel> getTalentLevels() {
        return Map.copyOf(talentLevels);
    }
}
