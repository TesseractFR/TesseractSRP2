package onl.tesseract.srp.market.adapter.userside.controller.event;

import onl.tesseract.srp.market.adapter.userside.controller.display.ShopDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.event.entity.ItemMergeEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.springframework.stereotype.Component;

/** Protège l'item flottant au-dessus d'un shop : il ne se ramasse, ne fusionne ni ne disparaît. */
@Component
public class ShopFloatingItemListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onFloatingItemPickup(InventoryPickupItemEvent event) {
        if (ShopDisplay.isFloatingItem(event.getItem())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onFloatingItemMerge(ItemMergeEvent event) {
        if (ShopDisplay.isFloatingItem(event.getEntity()) || ShopDisplay.isFloatingItem(event.getTarget())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onFloatingItemDespawn(ItemDespawnEvent event) {
        if (ShopDisplay.isFloatingItem(event.getEntity())) {
            event.setCancelled(true);
        }
    }
}
