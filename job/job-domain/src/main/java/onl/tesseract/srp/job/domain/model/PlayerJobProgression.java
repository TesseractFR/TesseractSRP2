package onl.tesseract.srp.job.domain.model;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.exception.NotEnoughTalentPointsException;
import onl.tesseract.srp.job.domain.model.exception.TalentLockedException;
import onl.tesseract.srp.job.domain.model.exception.TalentMaxLevelReachedException;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.model.talent.Talents;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Progression d'un joueur dans un métier : niveau, expérience, points de talent disponibles et niveau de chaque
 * talent acheté. Un joueur commence au niveau 1 avec 1 point, puis gagne 1 point à chaque niveau.
 */
public class PlayerJobProgression {

    @Getter
    private final PlayerId playerId;
    @Getter
    private final JobName jobName;
    @Getter
    private JobLevel level;
    @Getter
    private JobExperience experience;
    @Getter
    private TalentPoints availableTalentPoints;
    private final Map<TalentName, Integer> talentLevels;

    /**
     * Reconstitue une progression enregistrée.
     *
     * @param playerId              le joueur
     * @param jobName               le métier
     * @param level                 le niveau atteint
     * @param experience            l'expérience accumulée depuis le dernier passage de niveau
     * @param availableTalentPoints les points de talent non dépensés
     * @param talentLevels          le niveau de chaque talent acheté ; un talent absent est au niveau 0
     * @throws IllegalArgumentException si un niveau de talent est négatif
     */
    public PlayerJobProgression(PlayerId playerId,
                                JobName jobName,
                                JobLevel level,
                                JobExperience experience,
                                TalentPoints availableTalentPoints,
                                Map<TalentName, Integer> talentLevels) {
        this.playerId = Objects.requireNonNull(playerId, "playerId");
        this.jobName = Objects.requireNonNull(jobName, "jobName");
        this.level = Objects.requireNonNull(level, "level");
        this.experience = Objects.requireNonNull(experience, "experience");
        this.availableTalentPoints = Objects.requireNonNull(availableTalentPoints, "availableTalentPoints");
        talentLevels.forEach((talentName, talentLevel) -> {
            if (talentLevel < 0) {
                throw new IllegalArgumentException(
                        "Le niveau du talent " + talentName.value() + " ne peut pas être négatif : " + talentLevel);
            }
        });
        this.talentLevels = new HashMap<>(talentLevels);
    }

    /**
     * Crée la progression d'un joueur qui débute dans un métier : niveau 1, aucune expérience, 1 point de talent.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     * @return la progression de départ
     */
    public static PlayerJobProgression start(PlayerId playerId, JobName jobName) {
        return new PlayerJobProgression(playerId, jobName, JobLevel.FIRST, JobExperience.NONE, TalentPoints.ONE,
                Map.of());
    }

    /**
     * Donne le niveau de chaque talent acheté.
     *
     * @return une vue non modifiable des niveaux ; un talent absent est au niveau 0
     */
    public Map<TalentName, Integer> getTalentLevels() {
        return Collections.unmodifiableMap(talentLevels);
    }

    /**
     * Donne le niveau du joueur dans un talent.
     *
     * @param talentName le talent
     * @return le niveau, 0 si le joueur ne l'a jamais acheté
     */
    public int getTalentLevel(TalentName talentName) {
        return talentLevels.getOrDefault(talentName, 0);
    }

    /**
     * Indique si les prérequis d'un talent sont remplis : il n'a aucun parent, ou au moins un de ses parents
     * a un niveau dans cette progression.
     *
     * @param talent le talent
     * @return {@code true} si le talent est accessible
     */
    public boolean isTalentAvailable(Talent talent) {
        return talent.parents().isEmpty() || talent.parents().stream().anyMatch(parent -> getTalentLevel(parent) > 0);
    }

    /**
     * Cherche le prix du prochain niveau d'un talent pour ce joueur.
     *
     * @param talent le talent
     * @return le prix du niveau suivant, ou vide si le joueur a déjà le talent à son niveau maximal
     */
    public Optional<TalentPoints> findNextTalentPrice(Talent talent) {
        return talent.findPriceForLevel(getTalentLevel(talent.name()) + 1);
    }

    /**
     * Indique si le joueur peut acheter le prochain niveau d'un talent : prérequis remplis, niveau maximal
     * pas encore atteint et assez de points disponibles.
     *
     * @param talent le talent
     * @return {@code true} si {@link #purchaseTalent(Talent)} réussirait
     */
    public boolean canPurchaseTalent(Talent talent) {
        return isTalentAvailable(talent)
                && findNextTalentPrice(talent).map(availableTalentPoints::isAtLeast).orElse(false);
    }

    /**
     * Achète le prochain niveau d'un talent : son prix est retiré des points disponibles.
     *
     * @param talent le talent, qui doit appartenir au métier de cette progression
     * @throws TalentLockedException          si le talent a des parents et qu'aucun n'est acquis
     * @throws TalentMaxLevelReachedException si le talent est déjà à son niveau maximal
     * @throws NotEnoughTalentPointsException si les points disponibles ne couvrent pas le prix
     */
    public void purchaseTalent(Talent talent) {
        if (!isTalentAvailable(talent)) {
            throw new TalentLockedException(playerId, jobName, talent.name());
        }
        TalentPoints price = findNextTalentPrice(talent).orElseThrow(
                () -> new TalentMaxLevelReachedException(playerId, jobName, talent.name(), talent.maxLevel()));
        if (!availableTalentPoints.isAtLeast(price)) {
            throw new NotEnoughTalentPointsException(playerId, jobName, talent.name(), price, availableTalentPoints);
        }
        availableTalentPoints = availableTalentPoints.subtract(price);
        talentLevels.merge(talent.name(), 1, Integer::sum);
    }

    /**
     * Ajoute de l'expérience et fait passer autant de niveaux qu'elle le permet, chacun rapportant 1 point de
     * talent. Au niveau maximal, l'expérience n'est plus comptée et reste à 0.
     *
     * @param gained l'expérience gagnée
     * @param curve  la courbe de progression, commune à tous les métiers
     * @return le nombre de niveaux gagnés, 0 si aucun
     */
    public int addExperience(JobExperience gained, JobProgressionCurve curve) {
        JobExperience accumulated = experience.add(gained);
        int levelsGained = 0;
        while (!curve.isMaxLevel(level) && accumulated.isAtLeast(curve.experienceToLevelUp(level))) {
            accumulated = accumulated.subtract(curve.experienceToLevelUp(level));
            level = level.next();
            availableTalentPoints = availableTalentPoints.add(TalentPoints.ONE);
            levelsGained++;
        }
        experience = curve.isMaxLevel(level) ? JobExperience.NONE : accumulated;
        return levelsGained;
    }

    /**
     * Indique si le joueur peut obtenir un objet du métier : il a un niveau dans au moins un talent
     * {@link Bonus#LOOT_CHANCE} de l'objet. Sans cela, la chance de l'objet vaut 0.
     *
     * @param item    l'objet
     * @param talents les talents du métier de cette progression
     * @return {@code true} si l'objet est débloqué
     */
    public boolean isItemUnlocked(Material item, Talents talents) {
        return talents.findAllByItemAndBonus(item, Bonus.LOOT_CHANCE).stream()
                .anyMatch(talent -> getTalentLevel(talent.name()) > 0);
    }
}
