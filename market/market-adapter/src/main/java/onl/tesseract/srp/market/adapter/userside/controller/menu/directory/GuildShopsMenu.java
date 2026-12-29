package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import onl.tesseract.lib.menu.Menu;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopQuotaService;

/** Shops d'une guilde. */
public class GuildShopsMenu extends ShopsMenu {
    private static final String BACKGROUND_ID = "tesseract:shop_guild_menu";

    /** @param previous menu rouvert par le bouton de retour */
    GuildShopsMenu(GuildShopOwner owner, ShopDirectoryService shopDirectoryService, ShopQuotaService shopQuotaService,
                   ShopOwnerTeleporter shopOwnerTeleporter, MarketMessageFormatter marketMessageFormatter, Menu previous) {
        super(BACKGROUND_ID, owner, shopDirectoryService, shopQuotaService, shopOwnerTeleporter, marketMessageFormatter, previous);
    }

    @Override
    protected String getShopCountLabel() {
        return "Shops de la guilde";
    }
}
