package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.market.domain.model.shop.ShopId;

/** Le coffre du shop n'a pas assez d'items pour la vente demandée. */
@Getter
public final class NotEnoughShopStockException extends MarketException {
    private final ShopId shopId;
    private final ItemQuantity requiredItems;

    public NotEnoughShopStockException(ShopId shopId, ItemQuantity requiredItems) {
        super("Le shop " + shopId.value() + " n'a pas " + requiredItems.value() + " items en stock");
        this.shopId = shopId;
        this.requiredItems = requiredItems;
    }
}
