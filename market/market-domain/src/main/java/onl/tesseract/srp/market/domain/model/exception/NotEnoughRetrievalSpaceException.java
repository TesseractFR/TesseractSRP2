package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.auction.RetrievalItemId;

/** L'inventaire du joueur n'a pas la place pour l'objet à récupérer. */
@Getter
public final class NotEnoughRetrievalSpaceException extends MarketException {
    private final transient PlayerId player;
    private final transient RetrievalItemId itemId;

    public NotEnoughRetrievalSpaceException(PlayerId player, RetrievalItemId itemId) {
        super("L'inventaire du joueur " + player.value() + " n'a pas la place pour l'objet " + itemId.value());
        this.player = player;
        this.itemId = itemId;
    }
}
