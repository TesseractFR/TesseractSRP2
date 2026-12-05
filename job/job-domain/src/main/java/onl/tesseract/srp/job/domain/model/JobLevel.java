package onl.tesseract.srp.job.domain.model;

/**
 * Niveau d'un joueur dans un métier. Un joueur commence au niveau 1.
 *
 * @param value le niveau, au moins 1
 */
public record JobLevel(int value) {

    /** Niveau de départ de tout joueur dans un métier. */
    public static final JobLevel FIRST = new JobLevel(1);

    public JobLevel {
        if (value < 1) {
            throw new IllegalArgumentException("Un niveau de métier vaut au moins 1 : " + value);
        }
    }

    /**
     * Donne le niveau suivant.
     *
     * @return le niveau immédiatement supérieur
     */
    public JobLevel next() {
        return new JobLevel(value + 1);
    }

    /**
     * Indique si ce niveau atteint ou dépasse un autre niveau.
     *
     * @param other le niveau de comparaison
     * @return {@code true} si ce niveau est supérieur ou égal à {@code other}
     */
    public boolean isAtLeast(JobLevel other) {
        return value >= other.value;
    }
}
