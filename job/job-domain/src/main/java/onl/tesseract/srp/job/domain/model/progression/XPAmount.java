package onl.tesseract.srp.job.domain.model.progression;

/** Montant d'XP de métier : XP accumulée vers le prochain niveau, gain ou coût d'un niveau. */
public record XPAmount(int value) {

    public static final XPAmount ZERO = new XPAmount(0);

    public XPAmount {
        if (value < 0) {
            throw new IllegalArgumentException("Le montant d'XP doit être non négatif : " + value);
        }
    }

    /**
     * Ajoute un montant d'XP.
     *
     * @param amount le montant ajouté
     * @return la somme des deux montants
     */
    public XPAmount add(XPAmount amount) {
        return new XPAmount(value + amount.value);
    }

    /**
     * Indique si ce montant suffit à payer un coût.
     *
     * @param cost le coût
     * @return {@code true} si ce montant est au moins égal au coût
     */
    public boolean isEnough(XPAmount cost) {
        return value >= cost.value;
    }

    /**
     * Retire un coût de ce montant.
     *
     * @param cost le coût retiré
     * @return le reste
     * @throws IllegalArgumentException si le coût dépasse ce montant
     */
    public XPAmount subtract(XPAmount cost) {
        return new XPAmount(value - cost.value);
    }

    /**
     * Applique un multiplicateur d'XP, par exemple celui des bonus de talent, arrondi à l'entier le plus proche.
     *
     * @param multiplier le multiplicateur, au moins 0
     * @return le montant multiplié
     */
    public XPAmount multiply(double multiplier) {
        if (multiplier < 0) {
            throw new IllegalArgumentException("Le multiplicateur d'XP ne peut pas être négatif : " + multiplier);
        }
        return new XPAmount((int) Math.round(value * multiplier));
    }

    /**
     * Indique si ce montant est nul.
     *
     * @return {@code true} si le montant vaut 0 XP
     */
    public boolean isZero() {
        return value == 0;
    }
}
