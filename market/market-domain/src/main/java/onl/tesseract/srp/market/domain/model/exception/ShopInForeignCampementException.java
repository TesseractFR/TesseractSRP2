package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;

/** Le coffre est dans le campement d'un autre joueur. */
@Getter
public final class ShopInForeignCampementException extends MarketException {
    private final PlayerId player;
    private final ShopLocation location;

    public ShopInForeignCampementException(PlayerId player, ShopLocation location) {
        super("Le joueur " + player.value() + " ne peut pas créer de shop dans le campement d'un autre joueur, en " + location);
        this.player = player;
        this.location = location;
    }
}
