package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.domain.model.shop.ShopId;

/** Le propriétaire a changé le prix du shop depuis que le joueur a ouvert l'échange : rien n'est échangé. */
@Getter
public final class ShopPriceChangedException extends MarketException {
    private final ShopId shopId;
    private final MoneyValue expectedUnitPrice;
    private final MoneyValue currentUnitPrice;

    public ShopPriceChangedException(ShopId shopId, MoneyValue expectedUnitPrice, MoneyValue currentUnitPrice) {
        super("Le prix du shop " + shopId.value() + " est passé de " + expectedUnitPrice.value() + " à " + currentUnitPrice.value() + " lys");
        this.shopId = shopId;
        this.expectedUnitPrice = expectedUnitPrice;
        this.currentUnitPrice = currentUnitPrice;
    }
}
