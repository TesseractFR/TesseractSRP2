package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionListingRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

/** Présente les annonces en cours de l'hôtel des ventes. */
public class AuctionBrowsingService {
    private final AuctionListingRepository auctionListingRepository;
    private final Clock clock;

    public AuctionBrowsingService(AuctionListingRepository auctionListingRepository, Clock clock) {
        this.auctionListingRepository = auctionListingRepository;
        this.clock = clock;
    }

    /** @return les annonces qui n'ont pas expiré, liste vide si aucune ; l'ordre est choisi par le joueur */
    public List<AuctionListing> findAllOngoingListings() {
        Instant now = clock.instant();
        return auctionListingRepository.findAll().stream()
                .filter(listing -> !listing.isExpiredAt(now))
                .toList();
    }
}
