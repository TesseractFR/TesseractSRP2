package onl.tesseract.srp.job.domain.model;

import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;

import java.util.Map;
import java.util.Objects;

/**
 * Courbe de progression, commune à tous les métiers pour qu'un niveau vaille autant d'un métier à l'autre :
 * l'expérience à accumuler pour atteindre chaque niveau, fixée niveau par niveau jusqu'au niveau maximal.
 *
 * @param maxLevel          niveau maximal des métiers
 * @param experienceToReach pour chaque niveau de 2 au niveau maximal, l'expérience à accumuler depuis le niveau
 *                          précédent pour l'atteindre
 */
public record JobProgressionCurve(JobLevel maxLevel, Map<JobLevel, JobExperience> experienceToReach) {

    /**
     * @throws InvalidJobConfigurationException si un niveau de 2 au niveau maximal n'a pas d'expérience ou en a
     *                                          une nulle, ou si un niveau hors de cet intervalle en a une
     */
    public JobProgressionCurve {
        Objects.requireNonNull(maxLevel, "maxLevel");
        experienceToReach = Map.copyOf(experienceToReach);
        for (int level = JobLevel.FIRST.next().value(); level <= maxLevel.value(); level++) {
            JobExperience experience = experienceToReach.getOrDefault(new JobLevel(level), JobExperience.NONE);
            if (experience.equals(JobExperience.NONE)) {
                throw invalid("l'expérience pour atteindre le niveau " + level + " manque ou ne vaut pas au moins 1");
            }
        }
        for (JobLevel level : experienceToReach.keySet()) {
            if (level.equals(JobLevel.FIRST) || !maxLevel.isAtLeast(level)) {
                throw invalid("le niveau " + level.value() + " n'est pas entre 2 et le niveau maximal "
                        + maxLevel.value());
            }
        }
    }

    /**
     * Donne l'expérience à accumuler pour passer d'un niveau au suivant.
     *
     * @param level le niveau de départ, inférieur au niveau maximal
     * @return l'expérience nécessaire pour atteindre le niveau suivant
     * @throws IllegalArgumentException si le niveau est le niveau maximal ou le dépasse : il n'a pas de suivant
     */
    public JobExperience experienceToLevelUp(JobLevel level) {
        if (isMaxLevel(level)) {
            throw new IllegalArgumentException("Aucun niveau ne suit le niveau " + level.value());
        }
        return experienceToReach.get(level.next());
    }

    /**
     * Indique si un niveau est le niveau maximal, ou le dépasse (configuration réduite après coup).
     *
     * @param level le niveau
     * @return {@code true} si aucun niveau supplémentaire ne peut être gagné
     */
    public boolean isMaxLevel(JobLevel level) {
        return level.isAtLeast(maxLevel);
    }

    private static InvalidJobConfigurationException invalid(String reason) {
        return new InvalidJobConfigurationException("Courbe de progression : " + reason);
    }
}
