package onl.tesseract.srp.commission.domain.model.commission;

/** Identifiant d'une commission enregistrée. */
public record CommissionId(long value) {

    /** Vérifie que l'identifiant est strictement positif, comme ceux que la base attribue. */
    public CommissionId {
        if (value < 1) {
            throw new IllegalArgumentException("Un identifiant vaut au moins 1 : " + value);
        }
    }
}
