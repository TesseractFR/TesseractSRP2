package onl.tesseract.srp.market.adapter.userside.controller.event;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.userside.controller.chest.ShopContainers;
import onl.tesseract.srp.market.adapter.userside.controller.display.ShopDisplay;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.exception.MarketException;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopAccessService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopManagementService;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.event.entity.ItemMergeEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.plugin.Plugin;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Protège les shops. Seul un gestionnaire casse le conteneur : casser le conteneur d'origine supprime le shop, casser l'autre
 * moitié d'un double coffre le réduit. Seul un gestionnaire agrandit le coffre en double coffre. La pancarte ne se
 * casse ni ne se modifie ; les explosions et les entonnoirs ne touchent ni le coffre ni la pancarte, et l'item flottant
 * ne se ramasse, ne fusionne ni ne disparaît.
 */
@Component
public class ShopProtectionListener implements Listener {
    private final ShopManagementService shopManagementService;
    private final ShopDirectoryService shopDirectoryService;
    private final ShopAccessService shopAccessService;
    private final ShopDisplay shopDisplay;
    private final MarketMessageFormatter marketMessageFormatter;
    private final Plugin plugin;

    public ShopProtectionListener(ShopManagementService shopManagementService, ShopDirectoryService shopDirectoryService,
                                  ShopAccessService shopAccessService, ShopDisplay shopDisplay,
                                  MarketMessageFormatter marketMessageFormatter, Plugin plugin) {
        this.shopManagementService = shopManagementService;
        this.shopDirectoryService = shopDirectoryService;
        this.shopAccessService = shopAccessService;
        this.shopDisplay = shopDisplay;
        this.marketMessageFormatter = marketMessageFormatter;
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onShopBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        Player player = event.getPlayer();
        if (ShopContainers.findSignShopId(block).isPresent()) {
            event.setCancelled(true);
            player.sendMessage(marketMessageFormatter.formatSignBreakDenied());
            return;
        }
        ShopContainers.findShopContainer(block).ifPresent(shopContainer -> {
            if (shopContainer.equals(block)) {
                deleteShop(event, shopContainer);
            } else {
                shrinkShop(event, shopContainer);
            }
        });
    }

    private void deleteShop(BlockBreakEvent event, Block shopContainer) {
        ShopContainers.findShopId(shopContainer).ifPresent(shopId -> {
            try {
                shopManagementService.deleteShop(new PlayerId(event.getPlayer().getUniqueId()), shopId);
                shopDisplay.remove(shopId, ShopContainers.toShopLocation(shopContainer));
            } catch (MarketException _) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(marketMessageFormatter.formatChestBreakDenied());
            }
        });
    }

    /** L'autre moitié d'un double coffre : le shop reste, sur un coffre simple, et son affichage suit. */
    private void shrinkShop(BlockBreakEvent event, Block shopContainer) {
        shopDirectoryService.findShopByLocation(ShopContainers.toShopLocation(shopContainer))
                .filter(shop -> canManage(event.getPlayer(), shop))
                .ifPresentOrElse(shop -> Bukkit.getScheduler().runTask(plugin, () -> shopDisplay.refresh(shop)), () -> {
                    event.setCancelled(true);
                    event.getPlayer().sendMessage(marketMessageFormatter.formatChestBreakDenied());
                });
    }

    @EventHandler(ignoreCancelled = true)
    public void onChestPlace(BlockPlaceEvent event) {
        Block placed = event.getBlockPlaced();
        if (!ShopContainers.isChest(placed)) {
            return;
        }
        ShopContainers.SIDES.stream()
                .map(placed::getRelative)
                .filter(ShopContainers::isChest)
                .map(ShopContainers::findShopContainer)
                .flatMap(Optional::stream)
                .map(shopContainer -> shopDirectoryService.findShopByLocation(ShopContainers.toShopLocation(shopContainer)))
                .flatMap(Optional::stream)
                .findFirst()
                .ifPresent(shop -> {
                    if (canManage(event.getPlayer(), shop)) {
                        Bukkit.getScheduler().runTask(plugin, () -> shopDisplay.refresh(shop));
                    } else {
                        event.setCancelled(true);
                        event.getPlayer().sendMessage(marketMessageFormatter.formatChestExtensionDenied());
                    }
                });
    }

    @EventHandler(ignoreCancelled = true)
    public void onSignChange(SignChangeEvent event) {
        if (ShopContainers.findSignShopId(event.getBlock()).isPresent()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(ShopProtectionListener::isShopBlock);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(ShopProtectionListener::isShopBlock);
    }

    @EventHandler(ignoreCancelled = true)
    public void onHopperTransfer(InventoryMoveItemEvent event) {
        if (ShopContainers.findShopContainer(event.getSource().getHolder(false)).isPresent()
                || ShopContainers.findShopContainer(event.getDestination().getHolder(false)).isPresent()) {
            event.setCancelled(true);
        }
    }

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
        Item item = event.getEntity();
        if (ShopDisplay.isFloatingItem(item)) {
            event.setCancelled(true);
        }
    }

    private boolean canManage(Player player, Shop shop) {
        return shopAccessService.canManage(new PlayerId(player.getUniqueId()), shop);
    }

    private static boolean isShopBlock(Block block) {
        return ShopContainers.findShopContainer(block).isPresent() || ShopContainers.findSignShopId(block).isPresent();
    }
}
