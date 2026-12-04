package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.auction.RetrievalItemId;

/** L'objet est dans la boîte de retrait d'un autre joueur. */
@Getter
public final class RetrievalItemNotOwnedException extends MarketException {
    private final PlayerId player;
    private final RetrievalItemId itemId;

    public RetrievalItemNotOwnedException(PlayerId player, RetrievalItemId itemId) {
        super("L'objet " + itemId.value() + " n'est pas dans la boîte de retrait du joueur " + player.value());
        this.player = player;
        this.itemId = itemId;
    }
}
