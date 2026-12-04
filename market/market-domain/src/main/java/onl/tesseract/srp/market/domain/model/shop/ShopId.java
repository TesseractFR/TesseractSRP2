package onl.tesseract.srp.market.domain.model.shop;

/** Identifiant d'un shop enregistré, attribué par la base. */
public record ShopId(long value) {

    /** Vérifie que l'identifiant est strictement positif, comme ceux que la base attribue. */
    public ShopId {
        if (value < 1) {
            throw new IllegalArgumentException("Un identifiant de shop vaut au moins 1 : " + value);
        }
    }
}
