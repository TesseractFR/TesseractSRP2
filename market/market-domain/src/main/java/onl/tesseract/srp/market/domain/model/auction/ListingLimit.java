package onl.tesseract.srp.market.domain.model.auction;

/** Nombre d'annonces qu'un vendeur peut avoir en même temps à l'hôtel des ventes. */
public record ListingLimit(int value) {
    /** Aucune annonce : un grade sans limite configurée. */
    public static final ListingLimit NONE = new ListingLimit(0);

    /** Vérifie que la limite n'est pas négative. */
    public ListingLimit {
        if (value < 0) {
            throw new IllegalArgumentException("Une limite d'annonces ne peut pas être négative : " + value);
        }
    }
}
