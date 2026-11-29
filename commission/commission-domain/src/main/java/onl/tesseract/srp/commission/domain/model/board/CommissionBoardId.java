package onl.tesseract.srp.commission.domain.model.board;

/** Identifiant d'un tableau de commissions enregistré. */
public record CommissionBoardId(long value) {

    /** Vérifie que l'identifiant est strictement positif, comme ceux que la base attribue. */
    public CommissionBoardId {
        if (value < 1) {
            throw new IllegalArgumentException("Un identifiant vaut au moins 1 : " + value);
        }
    }
}
