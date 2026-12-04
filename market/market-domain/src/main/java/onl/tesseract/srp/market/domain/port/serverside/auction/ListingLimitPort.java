package onl.tesseract.srp.market.domain.port.serverside.auction;

import onl.tesseract.srp.common.domain.model.PlayerId;

/** Port d'accès au nombre d'annonces autorisées, qui dépend du grade du joueur. */
public interface ListingLimitPort {
    /** @return nombre d'annonces que le joueur peut avoir en même temps */
    int getListingLimit(PlayerId player);
}
