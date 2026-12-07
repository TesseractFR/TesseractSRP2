package onl.tesseract.srp.job.domain.model.progression;

/** Niveau d'un joueur dans un métier, de 1 au niveau maximal de la courbe d'XP. */
public record JobLevel(int value) {

    /** Niveau d'un joueur qui n'a jamais pratiqué le métier. */
    public static final JobLevel START = new JobLevel(1);

    public JobLevel {
        if (value < 1) {
            throw new IllegalArgumentException("Le niveau de métier ne peut pas être inférieur à 1 : " + value);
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
}
