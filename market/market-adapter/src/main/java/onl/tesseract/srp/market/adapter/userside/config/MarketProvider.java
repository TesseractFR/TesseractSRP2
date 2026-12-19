package onl.tesseract.srp.market.adapter.userside.config;

import onl.tesseract.srp.market.adapter.userside.controller.task.AuctionListingPurgeTask;
import onl.tesseract.srp.market.domain.port.serverside.CustomItemPort;
import onl.tesseract.srp.market.domain.port.serverside.PlayerInventoryPort;
import onl.tesseract.srp.market.domain.port.serverside.PlayerMoneyPort;
import onl.tesseract.srp.market.domain.port.serverside.PlayerRankPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionConfigRepository;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionInventoryPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionListingRepository;
import onl.tesseract.srp.market.domain.port.serverside.auction.ContractScrollPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.ListingLimitConfigPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.RetrievalBoxRepository;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildBankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildRankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildShopPermissionPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopLimitConfigPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopRepository;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopStockPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.TerritoryPort;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionBrowsingService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingPurgeService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingWithdrawalService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionPurchaseService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionTaxService;
import onl.tesseract.srp.market.domain.port.userside.auction.ContractScrollValidityService;
import onl.tesseract.srp.market.domain.port.userside.auction.RetrievalBoxService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopAccessService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopCreationService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopManagementService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopTradeService;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Déclare les services du domaine du marché, qui n'ont aucune annotation Spring, et démarre la purge des annonces. */
@Configuration
public class MarketProvider {

    private static final Clock CLOCK = Clock.systemUTC();

    /** Horloge des menus du marché : la même que celle des services, pour afficher le temps restant qu'ils appliquent. */
    @Bean
    public Clock marketClock() {
        return CLOCK;
    }

    @Bean
    public ShopAccessService shopAccessService(GuildShopPermissionPort guildShopPermissionPort) {
        return new ShopAccessService(guildShopPermissionPort);
    }

    @Bean
    public ShopDirectoryService shopDirectoryService(ShopRepository shopRepository) {
        return new ShopDirectoryService(shopRepository);
    }

    @Bean
    public ShopCreationService shopCreationService(ShopRepository shopRepository, TerritoryPort territoryPort,
                                                   GuildShopPermissionPort guildShopPermissionPort,
                                                   PlayerRankPort playerRankPort, GuildRankPort guildRankPort,
                                                   ShopLimitConfigPort shopLimitConfigPort,
                                                   CustomItemPort customItemPort) {
        return new ShopCreationService(shopRepository, territoryPort, guildShopPermissionPort, playerRankPort,
                guildRankPort, shopLimitConfigPort, customItemPort);
    }

    @Bean
    public ShopManagementService shopManagementService(ShopRepository shopRepository, ShopDirectoryService shopDirectoryService,
                                                       ShopAccessService shopAccessService) {
        return new ShopManagementService(shopRepository, shopDirectoryService, shopAccessService);
    }

    @Bean
    public ShopTradeService shopTradeService(ShopStockPort shopStockPort, PlayerInventoryPort playerInventoryPort,
                                             PlayerMoneyPort playerMoneyPort, GuildBankPort guildBankPort,
                                             ShopDirectoryService shopDirectoryService, ShopAccessService shopAccessService) {
        return new ShopTradeService(shopStockPort, playerInventoryPort, playerMoneyPort, guildBankPort, shopDirectoryService,
                shopAccessService);
    }

    @Bean
    public AuctionListingService auctionListingService(AuctionListingRepository auctionListingRepository,
                                                       AuctionInventoryPort auctionInventoryPort, PlayerMoneyPort playerMoneyPort,
                                                       CustomItemPort customItemPort, ContractScrollPort contractScrollPort,
                                                       PlayerRankPort playerRankPort, ListingLimitConfigPort listingLimitConfigPort,
                                                       AuctionConfigRepository auctionConfigRepository) {
        return new AuctionListingService(auctionListingRepository, auctionInventoryPort, playerMoneyPort, customItemPort,
                contractScrollPort, playerRankPort, listingLimitConfigPort, auctionConfigRepository, CLOCK);
    }

    @Bean
    public AuctionListingWithdrawalService auctionListingWithdrawalService(AuctionListingRepository auctionListingRepository,
                                                                           RetrievalBoxRepository retrievalBoxRepository) {
        return new AuctionListingWithdrawalService(auctionListingRepository, retrievalBoxRepository);
    }

    @Bean
    public ContractScrollValidityService contractScrollValidityService(ContractScrollPort contractScrollPort) {
        return new ContractScrollValidityService(contractScrollPort);
    }

    @Bean
    public AuctionListingPurgeService auctionListingPurgeService(AuctionListingRepository auctionListingRepository,
                                                                 RetrievalBoxRepository retrievalBoxRepository,
                                                                 ContractScrollValidityService contractScrollValidityService) {
        return new AuctionListingPurgeService(auctionListingRepository, retrievalBoxRepository, contractScrollValidityService, CLOCK);
    }

    @Bean
    public AuctionPurchaseService auctionPurchaseService(AuctionListingRepository auctionListingRepository,
                                                         RetrievalBoxRepository retrievalBoxRepository,
                                                         AuctionInventoryPort auctionInventoryPort, PlayerMoneyPort playerMoneyPort,
                                                         ContractScrollValidityService contractScrollValidityService,
                                                         AuctionConfigRepository auctionConfigRepository) {
        return new AuctionPurchaseService(auctionListingRepository, retrievalBoxRepository, auctionInventoryPort, playerMoneyPort,
                contractScrollValidityService, auctionConfigRepository, CLOCK);
    }

    @Bean
    public RetrievalBoxService retrievalBoxService(RetrievalBoxRepository retrievalBoxRepository,
                                                   AuctionInventoryPort auctionInventoryPort, ContractScrollValidityService contractScrollValidityService) {
        return new RetrievalBoxService(retrievalBoxRepository, auctionInventoryPort, contractScrollValidityService);
    }

    @Bean
    public AuctionBrowsingService auctionBrowsingService(AuctionListingRepository auctionListingRepository) {
        return new AuctionBrowsingService(auctionListingRepository, CLOCK);
    }

    @Bean
    public AuctionTaxService auctionTaxService(AuctionConfigRepository auctionConfigRepository) {
        return new AuctionTaxService(auctionConfigRepository);
    }

    @Bean
    public SmartInitializingSingleton marketStartup(AuctionListingPurgeTask auctionListingPurgeTask) {
        return auctionListingPurgeTask::start;
    }
}
