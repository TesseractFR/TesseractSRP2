package onl.tesseract.srp.market.adapter.userside.config;

import onl.tesseract.srp.market.domain.port.serverside.CustomItemPort;
import onl.tesseract.srp.market.domain.port.serverside.PlayerInventoryPort;
import onl.tesseract.srp.market.domain.port.serverside.PlayerMoneyPort;
import onl.tesseract.srp.market.domain.port.serverside.PlayerRankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildBankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildRankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildShopPermissionPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopLimitConfigPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopRepository;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopStockPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.TerritoryPort;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopAccessService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopCreationService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopManagementService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopTradeService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Déclare les services des shops, qui n'ont aucune annotation Spring. */
@Configuration
public class MarketProvider {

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
}
