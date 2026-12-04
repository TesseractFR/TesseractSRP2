package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.market.domain.model.shop.ShopId;

/** Le coffre du shop n'a pas la place pour le rachat demandé. */
@Getter
public final class NotEnoughShopSpaceException extends MarketException {
    private final ShopId shopId;
    private final ItemQuantity requiredItems;

    public NotEnoughShopSpaceException(ShopId shopId, ItemQuantity requiredItems) {
        super("Le shop " + shopId.value() + " n'a pas la place pour " + requiredItems.value() + " items");
        this.shopId = shopId;
        this.requiredItems = requiredItems;
    }
}
