package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;

/** Lot d'items custom vide : un lot compte au moins un item. */
@Getter
public final class InvalidLotQuantityException extends MarketException {
    private final transient ItemQuantity quantity;

    public InvalidLotQuantityException(ItemQuantity quantity) {
        super("Quantité de lot invalide : " + quantity.value());
        this.quantity = quantity;
    }
}
