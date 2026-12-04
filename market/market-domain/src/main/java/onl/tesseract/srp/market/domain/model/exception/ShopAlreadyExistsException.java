package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;

/** Le coffre est déjà un shop. */
@Getter
public final class ShopAlreadyExistsException extends MarketException {
    private final ShopLocation location;

    public ShopAlreadyExistsException(ShopLocation location) {
        super("Un shop existe déjà en " + location);
        this.location = location;
    }
}
