package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import onl.tesseract.lib.menu.Menu;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopQuotaService;

/** Shops du campement d'un joueur. */
public class CampementShopsMenu extends ShopsMenu {
    private static final String BACKGROUND_ID = "tesseract:shop_campement_menu";

    /** @param previous menu rouvert par le bouton de retour */
    CampementShopsMenu(PlayerShopOwner owner, ShopDirectoryService shopDirectoryService, ShopQuotaService shopQuotaService,
                       ShopOwnerTeleporter shopOwnerTeleporter, MarketMessageFormatter marketMessageFormatter, Menu previous) {
        super(BACKGROUND_ID, owner, shopDirectoryService, shopQuotaService, shopOwnerTeleporter, marketMessageFormatter, previous);
    }

    @Override
    protected String getShopCountLabel() {
        return "Shops de ton campement";
    }
}
