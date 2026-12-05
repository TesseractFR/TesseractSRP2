package onl.tesseract.srp.job.domain.model;

import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;

import java.util.Objects;

/**
 * Courbe de progression d'un métier : passer du niveau n au niveau n+1 coûte {@code experiencePerLevel × n}.
 *
 * @param experiencePerLevel expérience de base d'un niveau, au moins 1
 * @param maxLevel           niveau maximal du métier
 */
public record JobProgressionCurve(JobExperience experiencePerLevel, JobLevel maxLevel) {

    /**
     * @throws InvalidJobConfigurationException si l'expérience de base est nulle
     */
    public JobProgressionCurve {
        Objects.requireNonNull(experiencePerLevel, "experiencePerLevel");
        Objects.requireNonNull(maxLevel, "maxLevel");
        if (experiencePerLevel.equals(JobExperience.NONE)) {
            throw new InvalidJobConfigurationException("L'expérience par niveau doit valoir au moins 1");
        }
    }

    /**
     * Donne l'expérience à accumuler pour passer d'un niveau au suivant.
     *
     * @param level le niveau de départ
     * @return l'expérience nécessaire pour atteindre le niveau suivant
     */
    public JobExperience experienceToLevelUp(JobLevel level) {
        return experiencePerLevel.multiply(level.value());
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
}
