package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.market.domain.model.shop.ShopId;

/** Le shop n'existe plus. */
@Getter
public final class ShopNotFoundException extends MarketException {
    private final ShopId shopId;

    public ShopNotFoundException(ShopId shopId) {
        super("Le shop " + shopId.value() + " n'existe pas");
        this.shopId = shopId;
    }
}
