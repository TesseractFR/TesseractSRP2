package onl.tesseract.srp.job.domain.model.talent;

import onl.tesseract.srp.job.domain.model.progression.JobLevel;

/** Nombre de points de talent d'un joueur dans un métier. */
public record TalentPoints(int value) {

    /** Points donnés au départ de chaque métier, de quoi débloquer un premier item. */
    public static final TalentPoints STARTING = new TalentPoints(1);

    public TalentPoints {
        if (value < 0) {
            throw new IllegalArgumentException("Les points de talent ne peuvent pas être négatifs : " + value);
        }
    }

    /**
     * Donne le total de points gagnés à un niveau de métier : 1 au départ, puis 1 par niveau passé.
     *
     * @param level le niveau de métier
     * @return le total de points gagnés à ce niveau
     */
    public static TalentPoints totalAt(JobLevel level) {
        return STARTING.earn(level.value() - JobLevel.START.value());
    }

    /**
     * Indique si ces points suffisent à payer un prix.
     *
     * @param price le prix en points
     * @return {@code true} si les points couvrent le prix
     */
    public boolean covers(TalentPoints price) {
        return value >= price.value;
    }

    /**
     * Ajoute des points.
     *
     * @param amount le nombre de points gagnés
     * @return les points après le gain
     * @throws IllegalArgumentException si le gain est négatif
     */
    public TalentPoints earn(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Le gain de points de talent ne peut pas être négatif : " + amount);
        }
        return new TalentPoints(value + amount);
    }

    /**
     * Retire des points.
     *
     * @param price le prix en points
     * @return les points restants
     * @throws IllegalArgumentException si les points ne couvrent pas le prix
     */
    public TalentPoints spend(TalentPoints price) {
        if (!covers(price)) {
            throw new IllegalArgumentException("Points de talent insuffisants : " + value + " pour un prix de " + price);
        }
        return new TalentPoints(value - price.value);
    }
}
