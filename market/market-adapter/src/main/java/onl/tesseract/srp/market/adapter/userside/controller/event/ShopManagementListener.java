package onl.tesseract.srp.market.adapter.userside.controller.event;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.userside.controller.chest.ShopContainers;
import onl.tesseract.srp.market.adapter.userside.controller.chest.ShopFinder;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ShopFormInput;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ShopManagementDialog;
import onl.tesseract.srp.market.adapter.userside.controller.display.ShopDisplay;
import onl.tesseract.srp.market.adapter.userside.controller.display.SignWood;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.exception.MarketException;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopMode;
import onl.tesseract.srp.market.domain.model.shop.ShopTerms;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopAccessService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopManagementService;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.springframework.stereotype.Component;

/** Gestion d'un shop. Un clic droit d'un gestionnaire sur la pancarte ouvre le formulaire de gestion. */
@Component
public class ShopManagementListener implements Listener {
    private final ShopManagementService shopManagementService;
    private final ShopDirectoryService shopDirectoryService;
    private final ShopAccessService shopAccessService;
    private final ShopFinder shopFinder;
    private final ShopDisplay shopDisplay;
    private final MarketMessageFormatter marketMessageFormatter;

    public ShopManagementListener(ShopManagementService shopManagementService, ShopDirectoryService shopDirectoryService,
                                  ShopAccessService shopAccessService, ShopFinder shopFinder, ShopDisplay shopDisplay,
                                  MarketMessageFormatter marketMessageFormatter) {
        this.shopManagementService = shopManagementService;
        this.shopDirectoryService = shopDirectoryService;
        this.shopAccessService = shopAccessService;
        this.shopFinder = shopFinder;
        this.shopDisplay = shopDisplay;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    /**
     * Avant la protection des territoires, qui interdit aux étrangers de cliquer une pancarte : le clic d'un gestionnaire
     * sur la pancarte de son shop est annulé ici, puis ignoré par la protection.
     */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onSignClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        PlayerId playerId = new PlayerId(player.getUniqueId());
        shopFinder.findShopOfSign(block).filter(shop -> shopAccessService.canManage(playerId, shop)).ifPresent(shop -> {
            event.setCancelled(true);
            openManagement(player, playerId, shop);
        });
    }

    private void openManagement(Player player, PlayerId playerId, Shop shop) {
        ShopTerms terms = shop.getTerms();
        player.showDialog(ShopManagementDialog.build(shop, marketMessageFormatter, shopDisplay.findSignWood(shop).orElse(SignWood.OAK),
                input -> changeTerms(player, playerId, shop, terms.mode(), input),
                input -> changeTerms(player, playerId, shop, terms.mode().getOpposite(), input),
                () -> deleteShop(player, playerId, shop),
                () -> player.sendMessage(marketMessageFormatter.formatInvalidNumber())));
    }

    private void changeTerms(Player player, PlayerId playerId, Shop shop, ShopMode mode, ShopFormInput input) {
        try {
            ShopTerms newTerms = input.toTerms(mode);
            shopManagementService.changeTerms(playerId, shop.getId(), newTerms);
            shopDisplay.changeSignWood(shopDirectoryService.getById(shop.getId()), input.signWood());
            player.sendMessage(marketMessageFormatter.formatShopUpdated(newTerms));
        } catch (MarketException refusal) {
            player.sendMessage(marketMessageFormatter.formatRefusal(refusal));
        }
    }

    private void deleteShop(Player player, PlayerId playerId, Shop shop) {
        try {
            shopManagementService.deleteShop(playerId, shop.getId());
            shopDisplay.remove(shop.getId(), shop.getLocation());
            ShopContainers.findBlock(shop.getLocation()).ifPresent(ShopContainers::unmarkShopContainer);
            player.sendMessage(marketMessageFormatter.formatShopDeleted());
        } catch (MarketException refusal) {
            player.sendMessage(marketMessageFormatter.formatRefusal(refusal));
        }
    }
}
