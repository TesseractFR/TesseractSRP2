package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.market.domain.model.auction.ListingId;

/** L'annonce n'existe plus : vendue, retirée ou expirée. */
@Getter
public final class ListingNotFoundException extends MarketException {
    private final transient ListingId listingId;

    public ListingNotFoundException(ListingId listingId) {
        super("L'annonce " + listingId.value() + " n'existe plus");
        this.listingId = listingId;
    }
}
