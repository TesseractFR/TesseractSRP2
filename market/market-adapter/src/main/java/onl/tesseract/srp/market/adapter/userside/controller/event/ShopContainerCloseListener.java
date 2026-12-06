package onl.tesseract.srp.market.adapter.userside.controller.event;

import onl.tesseract.srp.market.adapter.userside.controller.chest.ShopFinder;
import onl.tesseract.srp.market.adapter.userside.controller.display.ShopDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.springframework.stereotype.Component;

/** Met à jour la pancarte d'un shop quand son coffre se referme : son gestionnaire a pu changer le stock. */
@Component
public class ShopContainerCloseListener implements Listener {
    private final ShopFinder shopFinder;
    private final ShopDisplay shopDisplay;

    public ShopContainerCloseListener(ShopFinder shopFinder, ShopDisplay shopDisplay) {
        this.shopFinder = shopFinder;
        this.shopDisplay = shopDisplay;
    }

    @EventHandler
    public void onChestClose(InventoryCloseEvent event) {
        shopFinder.findShopOfContainer(event.getInventory().getHolder()).ifPresent(shopDisplay::refresh);
    }
}
