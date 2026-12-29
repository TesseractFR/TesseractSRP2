package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import onl.tesseract.lib.menu.Menu;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopQuotaService;
import org.springframework.stereotype.Component;

/** Crée la liste des shops d'un propriétaire, pour l'annuaire et les menus des autres modules. */
@Component
public class OwnerShopsMenuFactory {
    private final ShopDirectoryService shopDirectoryService;
    private final ShopQuotaService shopQuotaService;
    private final ShopOwnerTeleporter shopOwnerTeleporter;
    private final MarketMessageFormatter marketMessageFormatter;

    public OwnerShopsMenuFactory(ShopDirectoryService shopDirectoryService, ShopQuotaService shopQuotaService,
                                 ShopOwnerTeleporter shopOwnerTeleporter, MarketMessageFormatter marketMessageFormatter) {
        this.shopDirectoryService = shopDirectoryService;
        this.shopQuotaService = shopQuotaService;
        this.shopOwnerTeleporter = shopOwnerTeleporter;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    /** @param previous menu rouvert par le bouton de retour */
    public OwnerShopsMenu create(ShopOwner owner, Menu previous) {
        return new OwnerShopsMenu(owner, shopDirectoryService, shopQuotaService, shopOwnerTeleporter, marketMessageFormatter,
                previous);
    }
}
