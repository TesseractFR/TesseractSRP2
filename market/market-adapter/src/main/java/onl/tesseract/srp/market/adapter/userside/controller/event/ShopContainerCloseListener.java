package onl.tesseract.srp.market.adapter.userside.controller.event;

import onl.tesseract.srp.market.adapter.userside.controller.chest.ShopContainers;
import onl.tesseract.srp.market.adapter.userside.controller.display.ShopDisplay;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.springframework.stereotype.Component;

/** Met à jour la pancarte d'un shop quand son coffre se referme : son gestionnaire a pu changer le stock. */
@Component
public class ShopContainerCloseListener implements Listener {
    private final ShopDirectoryService shopDirectoryService;
    private final ShopDisplay shopDisplay;

    public ShopContainerCloseListener(ShopDirectoryService shopDirectoryService, ShopDisplay shopDisplay) {
        this.shopDirectoryService = shopDirectoryService;
        this.shopDisplay = shopDisplay;
    }

    @EventHandler
    public void onChestClose(InventoryCloseEvent event) {
        ShopContainers.findShopContainer(event.getInventory().getHolder())
                .flatMap(shopContainer -> shopDirectoryService.findShopByLocation(ShopContainers.toShopLocation(shopContainer)))
                .ifPresent(shopDisplay::refresh);
    }
}
