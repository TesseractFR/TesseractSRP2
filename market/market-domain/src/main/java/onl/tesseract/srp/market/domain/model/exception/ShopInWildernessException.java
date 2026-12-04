package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;

/** Le coffre est dans la nature : un shop se crée dans un campement ou sur le territoire d'une guilde. */
@Getter
public final class ShopInWildernessException extends MarketException {
    private final PlayerId player;
    private final ShopLocation location;

    public ShopInWildernessException(PlayerId player, ShopLocation location) {
        super("Le joueur " + player.value() + " ne peut pas créer de shop dans la nature, en " + location);
        this.player = player;
        this.location = location;
    }
}
