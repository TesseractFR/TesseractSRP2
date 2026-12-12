package onl.tesseract.srp.job.domain.model.progression;

import lombok.NonNull;

/**
 * Où en est un joueur dans un métier, pour l'affichage : son niveau, l'XP accumulée vers le niveau suivant
 * et l'XP qu'il faut pour l'atteindre.
 *
 * @param level              le niveau de métier
 * @param experience         l'XP accumulée vers le niveau suivant
 * @param requiredExperience l'XP à accumuler pour passer au niveau suivant, {@link XPAmount#ZERO} au niveau maximal
 * @param maxLevel           {@code true} si le joueur a atteint le niveau maximal de la courbe
 */
public record JobExperienceProgress(
        @NonNull JobLevel level,
        @NonNull XPAmount experience,
        @NonNull XPAmount requiredExperience,
        boolean maxLevel
) {

    /**
     * Calcule la progression affichée d'un joueur selon la courbe d'XP.
     *
     * @param progression la progression du joueur dans le métier
     * @param curve       la courbe d'XP commune aux métiers
     * @return la progression à afficher
     */
    public static JobExperienceProgress of(PlayerJobProgression progression, ExperienceCurve curve) {
        JobLevel level = progression.getLevel();
        if (curve.isMaxLevel(level)) {
            return new JobExperienceProgress(level, progression.getExperience(), XPAmount.ZERO, true);
        }
        return new JobExperienceProgress(level, progression.getExperience(),
                curve.getCostToReach(level.next()), false);
    }
}
