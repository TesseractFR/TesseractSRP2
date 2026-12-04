package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;

/** L'inventaire du joueur n'a pas la place pour les items achetés. */
@Getter
public final class NotEnoughInventorySpaceException extends MarketException {
    private final PlayerId player;
    private final ItemQuantity requiredItems;

    public NotEnoughInventorySpaceException(PlayerId player, ItemQuantity requiredItems) {
        super("L'inventaire du joueur " + player.value() + " n'a pas la place pour " + requiredItems.value() + " items");
        this.player = player;
        this.requiredItems = requiredItems;
    }
}
