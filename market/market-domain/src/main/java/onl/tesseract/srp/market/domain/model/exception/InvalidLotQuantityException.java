package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;

/** Lot d'items custom vide : un lot compte au moins un item. */
@Getter
public final class InvalidLotQuantityException extends MarketException {
    private final int quantity;

    public InvalidLotQuantityException(int quantity) {
        super("Quantité de lot invalide : " + quantity);
        this.quantity = quantity;
    }
}
