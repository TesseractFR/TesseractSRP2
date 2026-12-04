package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.ShopId;

/** Un joueur ne commerce pas avec un shop qu'il gère. */
@Getter
public final class OwnShopTradeException extends MarketException {
    private final PlayerId player;
    private final ShopId shopId;

    public OwnShopTradeException(PlayerId player, ShopId shopId) {
        super("Le joueur " + player.value() + " gère le shop " + shopId.value());
        this.player = player;
        this.shopId = shopId;
    }
}
