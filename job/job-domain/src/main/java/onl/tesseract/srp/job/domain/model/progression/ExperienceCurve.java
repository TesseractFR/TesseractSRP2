package onl.tesseract.srp.job.domain.model.progression;

import lombok.NonNull;

import java.util.List;

/**
 * Courbe d'XP commune à tous les métiers, définie à la main niveau par niveau.
 * <p>
 * Le premier coût est celui du passage du niveau 1 au niveau 2, le suivant du niveau 2 au niveau 3, etc.
 * Le niveau maximal vaut donc le nombre de coûts plus un.
 *
 * @param levelCosts l'XP à accumuler pour passer chaque niveau, dans l'ordre
 */
public record ExperienceCurve(@NonNull List<XPAmount> levelCosts) {

    public ExperienceCurve {
        if (levelCosts.isEmpty()) {
            throw new IllegalArgumentException("La courbe d'XP doit définir au moins un niveau");
        }
        if (levelCosts.stream().anyMatch(cost -> cost.value() <= 0)) {
            throw new IllegalArgumentException("Chaque niveau de la courbe d'XP doit coûter au moins 1 XP");
        }
        levelCosts = List.copyOf(levelCosts);
    }

    /**
     * Donne le niveau maximal de la courbe.
     *
     * @return le niveau maximal
     */
    public JobLevel getMaxLevel() {
        return new JobLevel(JobLevel.START.value() + levelCosts.size());
    }

    /**
     * Indique si un niveau est le niveau maximal (ou au-delà).
     *
     * @param level le niveau
     * @return {@code true} si aucun niveau ne peut plus être passé
     */
    public boolean isMaxLevel(JobLevel level) {
        return level.value() >= getMaxLevel().value();
    }

    /**
     * Donne l'XP à accumuler depuis le niveau précédent pour atteindre un niveau.
     *
     * @param level le niveau visé, de 2 au niveau maximal
     * @return le coût de ce niveau
     * @throws IllegalArgumentException si le niveau n'est pas sur la courbe
     */
    public XPAmount getCostToReach(JobLevel level) {
        int index = level.value() - JobLevel.START.value() - 1;
        if (index < 0 || index >= levelCosts.size()) {
            throw new IllegalArgumentException("Niveau hors de la courbe d'XP : " + level.value());
        }
        return levelCosts.get(index);
    }
}
