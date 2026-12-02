package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;

/** Le vendeur n'a pas dans son inventaire l'objet qu'il veut mettre en vente. */
@Getter
public final class NotEnoughItemsToListException extends MarketException {
    private final transient PlayerId seller;
    private final transient AuctionItem item;

    public NotEnoughItemsToListException(PlayerId seller, AuctionItem item) {
        super("Le joueur " + seller.value() + " n'a pas " + item + " à mettre en vente");
        this.seller = seller;
        this.item = item;
    }
}
