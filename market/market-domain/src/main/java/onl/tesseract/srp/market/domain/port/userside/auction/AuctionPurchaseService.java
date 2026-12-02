package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.AuctionPurchase;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.ListingId;
import onl.tesseract.srp.market.domain.model.auction.TaxedSale;
import onl.tesseract.srp.market.domain.model.exception.InvalidContractScrollException;
import onl.tesseract.srp.market.domain.model.exception.ListingNotFoundException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughPlayerMoneyException;
import onl.tesseract.srp.market.domain.model.exception.OwnListingPurchaseException;
import onl.tesseract.srp.market.domain.port.serverside.PlayerMoneyPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionConfigRepository;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionInventoryPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionListingRepository;
import onl.tesseract.srp.market.domain.port.serverside.auction.ContractScrollPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.RetrievalBoxRepository;

import java.time.Clock;

/** Fait acheter les annonces de l'hôtel des ventes, et prélève la taxe sur le vendeur. */
public class AuctionPurchaseService {
    private final AuctionListingRepository auctionListingRepository;
    private final RetrievalBoxRepository retrievalBoxRepository;
    private final AuctionInventoryPort auctionInventoryPort;
    private final PlayerMoneyPort playerMoneyPort;
    private final ContractScrollPort contractScrollPort;
    private final AuctionConfigRepository auctionConfigRepository;
    private final Clock clock;

    public AuctionPurchaseService(AuctionListingRepository auctionListingRepository, RetrievalBoxRepository retrievalBoxRepository,
                                  AuctionInventoryPort auctionInventoryPort, PlayerMoneyPort playerMoneyPort,
                                  ContractScrollPort contractScrollPort, AuctionConfigRepository auctionConfigRepository,
                                  Clock clock) {
        this.auctionListingRepository = auctionListingRepository;
        this.retrievalBoxRepository = retrievalBoxRepository;
        this.auctionInventoryPort = auctionInventoryPort;
        this.playerMoneyPort = playerMoneyPort;
        this.contractScrollPort = contractScrollPort;
        this.auctionConfigRepository = auctionConfigRepository;
        this.clock = clock;
    }

    /**
     * L'acheteur paie le prix ; le vendeur touche le prix moins la taxe, même hors ligne, et la taxe est retirée
     * du jeu. L'objet va dans l'inventaire de l'acheteur, ou dans sa boîte de retrait s'il manque de place.
     *
     * @return l'achat effectué
     * @throws ListingNotFoundException si l'annonce a été vendue, retirée ou a expiré
     * @throws OwnListingPurchaseException si l'acheteur est le vendeur
     * @throws InvalidContractScrollException si le contrat du parchemin n'est plus valide : l'annonce est alors supprimée
     * @throws NotEnoughPlayerMoneyException si l'acheteur ne peut pas payer
     */
    public AuctionPurchase buy(PlayerId buyer, ListingId listingId) {
        AuctionListing listing = auctionListingRepository.findById(listingId)
                .filter(foundListing -> !foundListing.isExpiredAt(clock.instant()))
                .orElseThrow(() -> new ListingNotFoundException(listingId));
        if (listing.seller().equals(buyer)) {
            throw new OwnListingPurchaseException(buyer, listingId);
        }
        if (listing.item() instanceof ContractScroll(ContractId contractId) && !contractScrollPort.isValid(contractId)) {
            auctionListingRepository.delete(listingId);
            throw new InvalidContractScrollException(contractId);
        }
        if (!playerMoneyPort.withdraw(buyer, listing.price())) {
            throw new NotEnoughPlayerMoneyException(buyer, listing.price());
        }
        auctionListingRepository.delete(listingId);
        boolean deliveredToRetrievalBox = !auctionInventoryPort.hasSpaceFor(buyer, listing.item());
        if (deliveredToRetrievalBox) {
            retrievalBoxRepository.add(buyer, listing.item());
        } else {
            auctionInventoryPort.give(buyer, listing.item());
        }
        TaxedSale sale = auctionConfigRepository.getTax().applyTo(listing.price());
        playerMoneyPort.deposit(listing.seller(), sale.getSellerEarnings());
        return new AuctionPurchase(listing, sale, deliveredToRetrievalBox);
    }
}
