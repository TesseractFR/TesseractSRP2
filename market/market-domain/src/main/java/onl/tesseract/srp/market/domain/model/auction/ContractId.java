package onl.tesseract.srp.market.domain.model.auction;

/** Identifiant d'un contrat dans le module contrat, porté par son parchemin. */
public record ContractId(long value) {

    /** Vérifie que l'identifiant est strictement positif, comme ceux que le module contrat attribue. */
    public ContractId {
        if (value < 1) {
            throw new IllegalArgumentException("Un identifiant de contrat vaut au moins 1 : " + value);
        }
    }
}
