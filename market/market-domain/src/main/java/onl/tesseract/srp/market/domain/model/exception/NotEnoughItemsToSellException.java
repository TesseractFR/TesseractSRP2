package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;

/** Le joueur n'a pas les items qu'il veut vendre au shop. */
@Getter
public final class NotEnoughItemsToSellException extends MarketException {
    private final PlayerId player;
    private final ItemQuantity requiredItems;

    public NotEnoughItemsToSellException(PlayerId player, ItemQuantity requiredItems) {
        super("Le joueur " + player.value() + " n'a pas " + requiredItems.value() + " items à vendre");
        this.player = player;
        this.requiredItems = requiredItems;
    }
}
