package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.ListingId;
import onl.tesseract.srp.market.domain.model.exception.ListingNotFoundException;
import onl.tesseract.srp.market.domain.model.exception.ListingNotOwnedException;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionListingRepository;
import onl.tesseract.srp.market.domain.port.serverside.auction.RetrievalBoxRepository;

/** Laisse un vendeur retirer son annonce : l'objet part dans sa boîte de retrait. */
public class AuctionListingWithdrawalService {
    private final AuctionListingRepository auctionListingRepository;
    private final RetrievalBoxRepository retrievalBoxRepository;

    public AuctionListingWithdrawalService(AuctionListingRepository auctionListingRepository, RetrievalBoxRepository retrievalBoxRepository) {
        this.auctionListingRepository = auctionListingRepository;
        this.retrievalBoxRepository = retrievalBoxRepository;
    }

    /**
     * Retire l'annonce du vendeur : l'objet part dans sa boîte de retrait.
     *
     * @throws ListingNotFoundException si l'annonce n'existe plus
     * @throws ListingNotOwnedException si l'annonce est celle d'un autre vendeur
     */
    public void withdraw(PlayerId seller, ListingId listingId) {
        AuctionListing listing = auctionListingRepository.getById(listingId);
        if (!listing.seller().equals(seller)) {
            throw new ListingNotOwnedException(seller, listingId);
        }
        auctionListingRepository.delete(listingId);
        retrievalBoxRepository.add(seller, listing.item());
    }
}
