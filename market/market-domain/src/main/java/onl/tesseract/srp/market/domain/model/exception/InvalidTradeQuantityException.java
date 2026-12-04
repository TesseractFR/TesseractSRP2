package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;

/** Quantité invalide : une transaction porte sur au moins un item. */
@Getter
public final class InvalidTradeQuantityException extends MarketException {
    private final ItemQuantity quantity;

    public InvalidTradeQuantityException(ItemQuantity quantity) {
        super("Quantité invalide : " + quantity.value());
        this.quantity = quantity;
    }
}
