package onl.tesseract.srp.market.domain.model.shop;

/** Nombre de shops auquel un propriétaire a droit. */
public record ShopLimit(int value) {
    /** Aucun shop : un grade ou un rang sans limite configurée. */
    public static final ShopLimit NONE = new ShopLimit(0);

    /** Vérifie que la limite n'est pas négative. */
    public ShopLimit {
        if (value < 0) {
            throw new IllegalArgumentException("Une limite de shops ne peut pas être négative : " + value);
        }
    }

    /** @return {@code true} si cette limite est strictement supérieure à l'autre */
    public boolean isAboveThan(ShopLimit other) {
        return value > other.value;
    }
}
