package onl.tesseract.srp.job.domain.model;

/**
 * Quantité d'expérience de métier.
 *
 * @param value la quantité, jamais négative
 */
public record JobExperience(long value) {

    /** Aucune expérience. */
    public static final JobExperience NONE = new JobExperience(0);

    public JobExperience {
        if (value < 0) {
            throw new IllegalArgumentException("Une expérience de métier ne peut pas être négative : " + value);
        }
    }

    /**
     * Ajoute une quantité d'expérience.
     *
     * @param other la quantité à ajouter
     * @return la somme des deux quantités
     */
    public JobExperience add(JobExperience other) {
        return new JobExperience(value + other.value);
    }

    /**
     * Retire une quantité d'expérience.
     *
     * @param other la quantité à retirer
     * @return la différence des deux quantités
     * @throws IllegalArgumentException si {@code other} dépasse cette quantité
     */
    public JobExperience subtract(JobExperience other) {
        return new JobExperience(value - other.value);
    }

    /**
     * Multiplie cette quantité d'expérience.
     *
     * @param factor le multiplicateur, positif ou nul
     * @return le produit
     */
    public JobExperience multiply(int factor) {
        return new JobExperience(value * factor);
    }

    /**
     * Indique si cette quantité atteint ou dépasse une autre quantité.
     *
     * @param other la quantité de comparaison
     * @return {@code true} si cette quantité est supérieure ou égale à {@code other}
     */
    public boolean isAtLeast(JobExperience other) {
        return value >= other.value;
    }
}
