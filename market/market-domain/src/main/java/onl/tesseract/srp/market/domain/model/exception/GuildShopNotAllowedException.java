package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;

/** Le coffre est sur le territoire d'une guilde dont le joueur ne gère pas les shops. */
@Getter
public final class GuildShopNotAllowedException extends MarketException {
    private final PlayerId player;
    private final ShopLocation location;

    public GuildShopNotAllowedException(PlayerId player, ShopLocation location) {
        super("Le joueur " + player.value() + " ne gère pas les shops de la guilde en " + location);
        this.player = player;
        this.location = location;
    }
}
