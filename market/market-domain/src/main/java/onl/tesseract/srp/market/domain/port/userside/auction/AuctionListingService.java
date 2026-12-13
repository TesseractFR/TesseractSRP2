package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.AuctionListingDraft;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import onl.tesseract.srp.market.domain.model.auction.ListingLimit;
import onl.tesseract.srp.market.domain.model.auction.ListingQuota;
import onl.tesseract.srp.market.domain.model.exception.InvalidContractScrollException;
import onl.tesseract.srp.market.domain.model.exception.InvalidListingPriceException;
import onl.tesseract.srp.market.domain.model.exception.ListingLimitReachedException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughItemsToListException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughPlayerMoneyException;
import onl.tesseract.srp.market.domain.model.exception.NotSellableAtAuctionException;
import onl.tesseract.srp.market.domain.model.exception.ScrollPriceAboveCapException;
import onl.tesseract.srp.market.domain.port.serverside.CustomItemPort;
import onl.tesseract.srp.market.domain.port.serverside.PlayerMoneyPort;
import onl.tesseract.srp.market.domain.port.serverside.PlayerRankPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionConfigRepository;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionInventoryPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionListingRepository;
import onl.tesseract.srp.market.domain.port.serverside.auction.ContractScrollPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.ListingLimitConfigPort;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.util.List;

/** Met en vente les objets à l'hôtel des ventes, et donne au vendeur ses annonces, son quota et ce qu'il peut vendre. */
public class AuctionListingService {
    /** Un parchemin se vend seul : il occupe un stack. */
    private static final int SCROLL_STACK_COUNT = 1;
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);
    private final AuctionListingRepository auctionListingRepository;
    private final AuctionInventoryPort auctionInventoryPort;
    private final PlayerMoneyPort playerMoneyPort;
    private final CustomItemPort customItemPort;
    private final ContractScrollPort contractScrollPort;
    private final PlayerRankPort playerRankPort;
    private final ListingLimitConfigPort listingLimitConfigPort;
    private final AuctionConfigRepository auctionConfigRepository;
    private final Clock clock;

    public AuctionListingService(AuctionListingRepository auctionListingRepository,
                                 AuctionInventoryPort auctionInventoryPort, PlayerMoneyPort playerMoneyPort, CustomItemPort customItemPort,
                                 ContractScrollPort contractScrollPort, PlayerRankPort playerRankPort,
                                 ListingLimitConfigPort listingLimitConfigPort, AuctionConfigRepository auctionConfigRepository,
                                 Clock clock) {
        this.auctionListingRepository = auctionListingRepository;
        this.auctionInventoryPort = auctionInventoryPort;
        this.playerMoneyPort = playerMoneyPort;
        this.customItemPort = customItemPort;
        this.contractScrollPort = contractScrollPort;
        this.playerRankPort = playerRankPort;
        this.listingLimitConfigPort = listingLimitConfigPort;
        this.auctionConfigRepository = auctionConfigRepository;
        this.clock = clock;
    }

    /**
     * Met l'objet en vente : le vendeur paie le dépôt, et l'objet quitte son inventaire pour rester attaché à
     * l'annonce jusqu'à sa vente, son retrait ou son expiration.
     *
     * @return l'annonce créée
     * @throws InvalidListingPriceException si le prix est nul
     * @throws NotSellableAtAuctionException si l'item n'est pas custom
     * @throws InvalidContractScrollException si le contrat du parchemin a expiré ou n'existe plus
     * @throws ScrollPriceAboveCapException si le prix d'un parchemin dépasse son plafond
     * @throws ListingLimitReachedException si le vendeur a atteint son nombre d'annonces
     * @throws NotEnoughItemsToListException si le vendeur n'a pas l'objet dans son inventaire
     * @throws NotEnoughPlayerMoneyException si le vendeur ne peut pas payer le dépôt : l'objet reste dans son inventaire
     */
    public AuctionListing createListing(PlayerId seller, AuctionItem item, MoneyValue price) {
        // L'annonce est construite avant de toucher à l'inventaire : un prix refusé ne retire rien au vendeur.
        AuctionListingDraft draft = new AuctionListingDraft(seller, item, price,
                clock.instant().plus(auctionConfigRepository.getListingDuration()));
        switch (item) {
            case CustomItemLot lot -> requireCustomItem(lot);
            case ContractScroll scroll -> requirePriceUnderCap(scroll, price);
        }
        ListingQuota quota = getQuota(seller);
        if (quota.isReached()) {
            throw new ListingLimitReachedException(seller, quota.maxListings());
        }
        if (!auctionInventoryPort.hasItem(seller, item)) {
            throw new NotEnoughItemsToListException(seller, item);
        }
        playerMoneyPort.withdraw(seller, getDeposit(item));
        auctionInventoryPort.remove(seller, item);
        return auctionListingRepository.create(draft);
    }

    /** @return le dépôt à payer pour mettre l'objet en vente, selon le nombre de stacks qu'il occupe */
    public MoneyValue getDeposit(AuctionItem item) {
        int stackCount = switch (item) {
            case CustomItemLot lot -> lot.countStacks(auctionInventoryPort.getMaxStackSize(lot.material()));
            case ContractScroll _ -> SCROLL_STACK_COUNT;
        };
        return auctionConfigRepository.getDeposit().computeFor(stackCount);
    }

    /** @return les annonces en cours du vendeur et le nombre que son grade autorise, aucune si son grade n'est pas configuré */
    public ListingQuota getQuota(PlayerId seller) {
        ListingLimit listingLimit = listingLimitConfigPort.findListingLimit(playerRankPort.getPlayerGrade(seller))
                .orElse(ListingLimit.NONE);
        return new ListingQuota(auctionListingRepository.countBySeller(seller), listingLimit.value());
    }

    /** @return les lots d'items custom que le vendeur peut mettre en vente, un par matériau et qualité, liste vide s'il n'en a aucun */
    public List<CustomItemLot> findSellableLotsBySeller(PlayerId seller) {
        return auctionInventoryPort.findCustomItemLotsByPlayer(seller);
    }

    /** @return les annonces du vendeur, liste vide si aucune */
    public List<AuctionListing> findListingsBySeller(PlayerId seller) {
        return auctionListingRepository.findListingsBySeller(seller);
    }

    /** @return les parchemins de contrat encore valides que le vendeur porte, liste vide s'il n'en a aucun */
    public List<ContractScroll> findSellableScrollsBySeller(PlayerId seller) {
        return auctionInventoryPort.findContractScrollsByPlayer(seller);
    }

    /**
     * @return le prix maximal du parchemin, une part de la récompense de son contrat, arrondie à l'unité inférieure
     * @throws InvalidContractScrollException si le contrat a expiré ou n'existe plus
     */
    public MoneyValue getScrollMaxPrice(ContractScroll scroll) {
        MoneyValue reward = contractScrollPort.findReward(scroll.contractId())
                .orElseThrow(() -> new InvalidContractScrollException(scroll.contractId()));
        return new MoneyValue(reward.value()
                .multiply(BigDecimal.valueOf(auctionConfigRepository.getScrollMaxPricePercent()))
                .divide(ONE_HUNDRED, 0, RoundingMode.FLOOR));
    }

    private void requireCustomItem(CustomItemLot lot) {
        if (!customItemPort.isCustomMaterial(lot.material())) {
            throw new NotSellableAtAuctionException(lot.material());
        }
    }

    private void requirePriceUnderCap(ContractScroll scroll, MoneyValue price) {
        MoneyValue maxPrice = getScrollMaxPrice(scroll);
        if (price.value().compareTo(maxPrice.value()) > 0) {
            throw new ScrollPriceAboveCapException(scroll.contractId(), maxPrice);
        }
    }
}
