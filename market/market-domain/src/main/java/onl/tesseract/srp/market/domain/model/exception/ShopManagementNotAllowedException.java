package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.ShopId;

/** Le joueur ne gère pas ce shop. */
@Getter
public final class ShopManagementNotAllowedException extends MarketException {
    private final PlayerId player;
    private final ShopId shopId;

    public ShopManagementNotAllowedException(PlayerId player, ShopId shopId) {
        super("Le joueur " + player.value() + " ne gère pas le shop " + shopId.value());
        this.player = player;
        this.shopId = shopId;
    }
}
