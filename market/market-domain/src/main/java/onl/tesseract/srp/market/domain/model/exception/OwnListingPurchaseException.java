package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.auction.ListingId;

/** Un joueur n'achète pas sa propre annonce. */
@Getter
public final class OwnListingPurchaseException extends MarketException {
    private final transient PlayerId player;
    private final transient ListingId listingId;

    public OwnListingPurchaseException(PlayerId player, ListingId listingId) {
        super("Le joueur " + player.value() + " vend l'annonce " + listingId.value());
        this.player = player;
        this.listingId = listingId;
    }
}
