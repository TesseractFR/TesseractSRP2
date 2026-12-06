package onl.tesseract.srp.job.domain.model.talent;

/**
 * Nombre de points de talent : points disponibles d'un joueur ou prix d'un niveau de talent.
 *
 * @param value le nombre de points, jamais négatif
 */
public record TalentPoints(int value) {

    /** Un point de talent, gagné à chaque niveau de métier. */
    public static final TalentPoints ONE = new TalentPoints(1);

    public TalentPoints {
        if (value < 0) {
            throw new IllegalArgumentException("Un nombre de points de talent ne peut pas être négatif : " + value);
        }
    }

    /**
     * Ajoute des points.
     *
     * @param other les points à ajouter
     * @return la somme des deux nombres de points
     */
    public TalentPoints add(TalentPoints other) {
        return new TalentPoints(value + other.value);
    }

    /**
     * Retire des points.
     *
     * @param other les points à retirer
     * @return la différence des deux nombres de points
     * @throws IllegalArgumentException si {@code other} dépasse ce nombre de points
     */
    public TalentPoints subtract(TalentPoints other) {
        return new TalentPoints(value - other.value);
    }

    /**
     * Indique si ce nombre de points atteint ou dépasse un autre.
     *
     * @param other le nombre de points de comparaison, par exemple un prix
     * @return {@code true} si ce nombre est supérieur ou égal à {@code other}
     */
    public boolean isAtLeast(TalentPoints other) {
        return value >= other.value;
    }
}
