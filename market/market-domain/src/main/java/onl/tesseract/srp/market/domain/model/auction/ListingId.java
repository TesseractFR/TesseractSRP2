package onl.tesseract.srp.market.domain.model.auction;

/** Identifiant d'une annonce de l'hôtel des ventes, attribué par la base. */
public record ListingId(long value) {

    /** Vérifie que l'identifiant est strictement positif, comme ceux que la base attribue. */
    public ListingId {
        if (value < 1) {
            throw new IllegalArgumentException("Un identifiant d'annonce vaut au moins 1 : " + value);
        }
    }
}
