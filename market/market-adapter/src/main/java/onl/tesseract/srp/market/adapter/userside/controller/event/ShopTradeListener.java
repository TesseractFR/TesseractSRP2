package onl.tesseract.srp.market.adapter.userside.controller.event;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.market.adapter.userside.controller.chest.ShopFinder;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ShopTradeDialog;
import onl.tesseract.srp.market.adapter.userside.controller.display.ShopDisplay;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.exception.MarketException;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopTrade;
import onl.tesseract.srp.market.domain.model.shop.ShopTradeCapacity;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopAccessService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopTradeService;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Achat et vente dans un shop. Un clic droit d'un client sur la pancarte ou sur le conteneur ouvre l'échange ; un
 * gestionnaire ouvre le conteneur normalement, pour gérer le stock.
 */
@Component
public class ShopTradeListener implements Listener {
    private static final ItemQuantity ONE_ITEM = new ItemQuantity(1);

    private final ShopTradeService shopTradeService;
    private final ShopDirectoryService shopDirectoryService;
    private final ShopAccessService shopAccessService;
    private final ShopFinder shopFinder;
    private final ShopDisplay shopDisplay;
    private final MarketMessageFormatter marketMessageFormatter;

    public ShopTradeListener(ShopTradeService shopTradeService, ShopDirectoryService shopDirectoryService,
                             ShopAccessService shopAccessService, ShopFinder shopFinder, ShopDisplay shopDisplay,
                             MarketMessageFormatter marketMessageFormatter) {
        this.shopTradeService = shopTradeService;
        this.shopDirectoryService = shopDirectoryService;
        this.shopAccessService = shopAccessService;
        this.shopFinder = shopFinder;
        this.shopDisplay = shopDisplay;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    /**
     * Avant la protection des territoires, qui interdit aux étrangers d'ouvrir un coffre ou de cliquer une pancarte : le
     * clic d'un client est annulé ici, puis ignoré par la protection. Le clic d'un gestionnaire reste soumis à la protection.
     */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onShopClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || event.getHand() != EquipmentSlot.HAND || event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        PlayerId playerId = new PlayerId(player.getUniqueId());
        findClickedShop(block).filter(shop -> !shopAccessService.canManage(playerId, shop)).ifPresent(shop -> {
            event.setCancelled(true);
            openTrade(player, playerId, shop);
        });
    }

    private Optional<Shop> findClickedShop(Block block) {
        return shopFinder.findShopOfSign(block).or(() -> shopFinder.findShopOfContainer(block));
    }

    private void openTrade(Player player, PlayerId playerId, Shop shop) {
        try {
            ShopTradeCapacity capacity = shopTradeService.getTradeCapacity(playerId, shop.getId());
            // On propose un item à l'achat, et tout ce que le joueur peut vendre au rachat.
            ItemQuantity maxQuantity = capacity.getMaxQuantity();
            ItemQuantity initialQuantity = shop.getTerms().isSelling() || maxQuantity.isZero() ? ONE_ITEM : maxQuantity;
            player.showDialog(ShopTradeDialog.build(shop, capacity, marketMessageFormatter, initialQuantity,
                    quantity -> trade(player, playerId, shop, quantity),
                    () -> player.sendMessage(marketMessageFormatter.formatInvalidNumber())));
        } catch (MarketException refusal) {
            player.sendMessage(marketMessageFormatter.formatRefusal(refusal));
        }
    }

    /** {@code shop} est le shop tel qu'affiché à l'ouverture de l'échange : son prix est celui que le joueur a accepté. */
    private void trade(Player player, PlayerId playerId, Shop shop, ItemQuantity quantity) {
        MoneyValue displayedUnitPrice = shop.getTerms().unitPrice();
        boolean selling = shop.getTerms().isSelling();
        try {
            ShopTrade completedTrade = selling
                    ? shopTradeService.buy(playerId, shop.getId(), displayedUnitPrice, quantity)
                    : shopTradeService.sell(playerId, shop.getId(), displayedUnitPrice, quantity);
            player.sendMessage(selling
                    ? marketMessageFormatter.formatPurchase(completedTrade)
                    : marketMessageFormatter.formatSale(completedTrade));
            shopDisplay.refresh(shopDirectoryService.getById(shop.getId()));
        } catch (MarketException refusal) {
            player.sendMessage(marketMessageFormatter.formatTradeRefusal(refusal, playerId));
        }
    }
}
