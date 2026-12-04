package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.market.domain.model.shop.ShopId;

/** Le shop ne propose pas cette opération : il ne vend pas, ou il ne rachète pas. */
@Getter
public final class ShopOfferNotAvailableException extends MarketException {
    private final ShopId shopId;

    public ShopOfferNotAvailableException(ShopId shopId) {
        super("Le shop " + shopId.value() + " ne propose pas cette opération");
        this.shopId = shopId;
    }
}
