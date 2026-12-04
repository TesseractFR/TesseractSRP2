package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionListingRepository;
import onl.tesseract.srp.market.domain.port.serverside.auction.RetrievalBoxRepository;

import java.time.Clock;
import java.time.Instant;

/** Termine les annonces qui ne peuvent plus se vendre : expirées, ou parchemins dont le contrat n'est plus valide. */
public class AuctionListingPurgeService {
    private final AuctionListingRepository auctionListingRepository;
    private final RetrievalBoxRepository retrievalBoxRepository;
    private final ContractScrollValidityService contractScrollValidityService;
    private final Clock clock;

    public AuctionListingPurgeService(AuctionListingRepository auctionListingRepository, RetrievalBoxRepository retrievalBoxRepository,
                                      ContractScrollValidityService contractScrollValidityService, Clock clock) {
        this.auctionListingRepository = auctionListingRepository;
        this.retrievalBoxRepository = retrievalBoxRepository;
        this.contractScrollValidityService = contractScrollValidityService;
        this.clock = clock;
    }

    /**
     * Rend dans la boîte de retrait de leur vendeur les objets des annonces expirées, et supprime les annonces
     * de parchemins dont le contrat n'est plus valide : un tel parchemin ne vaut plus rien.
     */
    public void purgeEndedListings() {
        Instant now = clock.instant();
        for (AuctionListing listing : auctionListingRepository.findAll()) {
            if (contractScrollValidityService.findInvalidContract(listing.item()).isPresent()) {
                auctionListingRepository.delete(listing.id());
            } else if (listing.isExpiredAt(now)) {
                auctionListingRepository.delete(listing.id());
                retrievalBoxRepository.add(listing.seller(), listing.item());
            }
        }
    }
}
