package onl.tesseract.srp.market.domain.port.serverside.auction;

import onl.tesseract.srp.market.domain.model.auction.ListingLimit;
import onl.tesseract.srp.market.domain.model.auction.SellerGrade;

import java.util.Optional;

/** Port d'accès aux limites d'annonces de la configuration, par grade de joueur. */
public interface ListingLimitConfigPort {

    /** @return la limite d'annonces de ce grade, ou {@link Optional#empty()} s'il n'est pas configuré */
    Optional<ListingLimit> findListingLimit(SellerGrade grade);
}
