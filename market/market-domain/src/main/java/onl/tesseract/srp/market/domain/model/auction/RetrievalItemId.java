package onl.tesseract.srp.market.domain.model.auction;

/** Identifiant d'un objet de la boîte de retrait, attribué par la base. */
public record RetrievalItemId(long value) {

    /** Vérifie que l'identifiant est strictement positif, comme ceux que la base attribue. */
    public RetrievalItemId {
        if (value < 1) {
            throw new IllegalArgumentException("Un identifiant d'objet de la boîte de retrait vaut au moins 1 : " + value);
        }
    }
}
