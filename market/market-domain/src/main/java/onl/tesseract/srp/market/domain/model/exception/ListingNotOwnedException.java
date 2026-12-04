package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.auction.ListingId;

/** L'annonce est celle d'un autre vendeur. */
@Getter
public final class ListingNotOwnedException extends MarketException {
    private final PlayerId player;
    private final ListingId listingId;

    public ListingNotOwnedException(PlayerId player, ListingId listingId) {
        super("Le joueur " + player.value() + " ne vend pas l'annonce " + listingId.value());
        this.player = player;
        this.listingId = listingId;
    }
}
