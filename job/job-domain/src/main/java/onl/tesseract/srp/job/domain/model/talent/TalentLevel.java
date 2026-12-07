package onl.tesseract.srp.job.domain.model.talent;

/**
 * Niveau d'un talent : celui qu'un joueur y a acheté, ou le niveau maximal du talent.
 * Le niveau 0 signifie que le talent n'a jamais été acheté.
 */
public record TalentLevel(int value) {

    /** Niveau d'un talent jamais acheté. */
    public static final TalentLevel ZERO = new TalentLevel(0);

    public TalentLevel {
        if (value < 0) {
            throw new IllegalArgumentException("Le niveau d'un talent ne peut pas être négatif : " + value);
        }
    }

    /**
     * Donne le niveau suivant, celui qu'achète le joueur.
     *
     * @return le niveau immédiatement supérieur
     */
    public TalentLevel next() {
        return new TalentLevel(value + 1);
    }

    /**
     * Indique si le talent a au moins un niveau, ce qui ouvre l'accès à ses enfants.
     *
     * @return {@code true} si le niveau est supérieur à 0
     */
    public boolean isUnlocked() {
        return value > 0;
    }

    /**
     * Indique si ce niveau dépasse un autre niveau, par exemple le niveau maximal du talent.
     *
     * @param other le niveau comparé
     * @return {@code true} si ce niveau est strictement supérieur
     */
    public boolean isGreaterThan(TalentLevel other) {
        return value > other.value;
    }

    /**
     * Indique si ce niveau dépasse un autre niveau ou est égal, par exemple le niveau maximal du talent.
     *
     * @param other le niveau comparé
     * @return {@code true} si ce niveau est supérieur ou égal
     */
    public boolean isGreaterOrEgalThan(TalentLevel other) {
        return value >= other.value;
    }
}
