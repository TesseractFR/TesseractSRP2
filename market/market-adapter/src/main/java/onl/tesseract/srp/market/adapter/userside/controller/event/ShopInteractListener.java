package onl.tesseract.srp.market.adapter.userside.controller.event;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.adapter.userside.controller.chest.ShopContainers;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ShopCreationDialog;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ShopCreationInput;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ShopManagementDialog;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ShopManagementInput;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ShopTradeDialog;
import onl.tesseract.srp.market.adapter.userside.controller.display.ShopDisplay;
import onl.tesseract.srp.market.adapter.userside.controller.display.SignWood;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.exception.MarketException;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopMode;
import onl.tesseract.srp.market.domain.model.shop.ShopTerms;
import onl.tesseract.srp.market.domain.model.shop.ShopTrade;
import onl.tesseract.srp.market.domain.model.shop.ShopTradeCapacity;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopAccessService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopCreationService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopManagementService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopTradeService;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * Clics sur les shops. Un clic gauche accroupi avec un item en main sur un coffre ou un tonneau ordinaire ouvre la
 * création du shop : un simple clic gauche reste libre pour casser le coffre. Un clic droit sur la pancarte ou sur le
 * coffre ouvre l'achat ou la vente pour un client ; un gestionnaire ouvre le coffre normalement pour gérer le stock,
 * et la gestion du shop par la pancarte.
 */
@org.springframework.stereotype.Component
public class ShopInteractListener implements Listener {
    private final ShopCreationService shopCreationService;
    private final ShopManagementService shopManagementService;
    private final ShopTradeService shopTradeService;
    private final ShopDirectoryService shopDirectoryService;
    private final ShopAccessService shopAccessService;
    private final ShopDisplay shopDisplay;
    private final MarketMessageFormatter marketMessageFormatter;

    public ShopInteractListener(ShopCreationService shopCreationService, ShopManagementService shopManagementService,
                                ShopTradeService shopTradeService, ShopDirectoryService shopDirectoryService,
                                ShopAccessService shopAccessService, ShopDisplay shopDisplay,
                                MarketMessageFormatter marketMessageFormatter) {
        this.shopCreationService = shopCreationService;
        this.shopManagementService = shopManagementService;
        this.shopTradeService = shopTradeService;
        this.shopDirectoryService = shopDirectoryService;
        this.shopAccessService = shopAccessService;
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
        if (block == null || event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Player player = event.getPlayer();
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && ShopContainers.findSignShopId(block).isPresent()) {
            event.setCancelled(true);
            findShopOfSign(block).ifPresent(shop -> onSignClick(player, shop));
            return;
        }
        if (!ShopContainers.isShopContainer(block)) {
            return;
        }
        Optional<Shop> shop = ShopContainers.findShopContainer(block).flatMap(shopContainer -> shopDirectoryService.findShopByLocation(ShopContainers.toShopLocation(shopContainer)));
        if (event.getAction() == Action.LEFT_CLICK_BLOCK && player.isSneaking() && shop.isEmpty()
                && !player.getInventory().getItemInMainHand().isEmpty()) {
            event.setCancelled(true);
            openCreation(player, block, event.getBlockFace());
        } else if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            // Un gestionnaire ouvre le coffre normalement, pour gérer le stock.
            shop.filter(clickedShop -> !canManage(player, clickedShop)).ifPresent(clientShop -> {
                event.setCancelled(true);
                openTrade(player, clientShop);
            });
        }
    }

    private Optional<Shop> findShopOfSign(Block sign) {
        return ShopContainers.SIDES.stream()
                .map(sign::getRelative)
                .map(ShopContainers::findShopContainer)
                .flatMap(Optional::stream)
                .map(shopContainer -> shopDirectoryService.findShopByLocation(ShopContainers.toShopLocation(shopContainer)))
                .flatMap(Optional::stream)
                .filter(shop -> ShopContainers.findSignShopId(sign).equals(Optional.of(shop.getId())))
                .findFirst();
    }

    private void onSignClick(Player player, Shop shop) {
        if (canManage(player, shop)) {
            openManagement(player, shop);
        } else {
            openTrade(player, shop);
        }
    }

    private boolean canManage(Player player, Shop shop) {
        return shopAccessService.canManage(new PlayerId(player.getUniqueId()), shop);
    }

    // --- Création ---

    /**
     * Le domaine ne connaît que le matériau : c'est ici, où l'on voit l'item en main, qu'on refuse un item enchanté, renommé
     * ou à effet, que le shop ne pourrait pas reconnaître dans son coffre.
     */
    private void openCreation(Player player, Block chest, BlockFace clickedFace) {
        ItemStack heldItem = player.getInventory().getItemInMainHand();
        if (!heldItem.isSimilar(new ItemStack(heldItem.getType()))) {
            player.sendMessage(marketMessageFormatter.formatItemNotSimple());
            return;
        }
        findSignFace(chest, clickedFace).ifPresentOrElse(signFace -> {
            MaterialName material = new MaterialName(heldItem.getType().name());
            ShopLocation location = ShopContainers.toShopLocation(chest);
            player.showDialog(ShopCreationDialog.build(material, marketMessageFormatter,
                    input -> createShop(player, chest, signFace, location, material, input),
                    () -> player.sendMessage(marketMessageFormatter.formatInvalidNumber())));
        }, () -> player.sendMessage(marketMessageFormatter.formatSignSpaceMissing()));
    }

    /** La pancarte va sur la face cliquée si elle est libre, sinon sur l'avant du conteneur, sinon sur un autre côté libre. */
    private static Optional<BlockFace> findSignFace(Block container, BlockFace clickedFace) {
        Stream<BlockFace> front = container.getBlockData() instanceof Directional directional ? Stream.of(directional.getFacing()) : Stream.empty();
        return Stream.of(Stream.of(clickedFace), front, ShopContainers.SIDES.stream())
                .flatMap(faces -> faces)
                .filter(ShopContainers.SIDES::contains)
                .filter(face -> container.getRelative(face).isEmpty())
                .findFirst();
    }

    private void createShop(Player player, Block container, BlockFace signFace, ShopLocation location, MaterialName material,
                            ShopCreationInput input) {
        try {
            Shop shop = shopCreationService.createShop(new PlayerId(player.getUniqueId()), location, material,
                    new ShopTerms(input.mode(), MoneyValue.of(input.unitPrice())));
            ShopContainers.mark(container, shop.getId(), signFace);
            shopDisplay.placeSign(container, signFace, shop, input.signWood());
            shopDisplay.refresh(shop);
            player.sendMessage(marketMessageFormatter.formatShopCreated(shop));
        } catch (MarketException refusal) {
            player.sendMessage(marketMessageFormatter.formatRefusal(refusal));
        }
    }

    // --- Gestion ---

    private void openManagement(Player player, Shop shop) {
        PlayerId playerId = new PlayerId(player.getUniqueId());
        ShopTerms terms = shop.getTerms();
        player.showDialog(ShopManagementDialog.build(shop, marketMessageFormatter, shopDisplay.findSignWood(shop).orElse(SignWood.OAK),
                input -> changeTerms(player, playerId, shop, terms.mode(), input),
                input -> changeTerms(player, playerId, shop, terms.mode().getOpposite(), input),
                () -> deleteShop(player, playerId, shop),
                () -> player.sendMessage(marketMessageFormatter.formatInvalidNumber())));
    }

    private void changeTerms(Player player, PlayerId playerId, Shop shop, ShopMode mode, ShopManagementInput input) {
        try {
            ShopTerms newTerms = new ShopTerms(mode, MoneyValue.of(input.unitPrice()));
            shopManagementService.changeTerms(playerId, shop.getId(), newTerms);
            shopDirectoryService.findShopByLocation(shop.getLocation()).ifPresent(updated -> shopDisplay.changeSignWood(updated, input.signWood()));
            player.sendMessage(marketMessageFormatter.formatShopUpdated(newTerms));
        } catch (MarketException refusal) {
            player.sendMessage(marketMessageFormatter.formatRefusal(refusal));
        }
    }

    private void deleteShop(Player player, PlayerId playerId, Shop shop) {
        try {
            shopManagementService.deleteShop(playerId, shop.getId());
            shopDisplay.remove(shop.getId(), shop.getLocation());
            Optional.ofNullable(player.getServer().getWorld(shop.getLocation().world()))
                    .map(world -> world.getBlockAt(shop.getLocation().x(), shop.getLocation().y(), shop.getLocation().z()))
                    .ifPresent(ShopContainers::unmark);
            player.sendMessage(marketMessageFormatter.formatShopDeleted());
        } catch (MarketException refusal) {
            player.sendMessage(marketMessageFormatter.formatRefusal(refusal));
        }
    }

    // --- Achat et vente ---

    private void openTrade(Player player, Shop shop) {
        try {
            ShopTradeCapacity capacity = shopTradeService.getTradeCapacity(new PlayerId(player.getUniqueId()), shop.getId());
            // On propose un item à l'achat, et tout ce que le joueur peut vendre au rachat.
            int initialQuantity = shop.getTerms().isSelling() ? 1 : Math.max(1, capacity.getMaxQuantity().value());
            player.showDialog(ShopTradeDialog.build(shop, capacity, marketMessageFormatter, initialQuantity,
                    quantity -> trade(player, shop, new ItemQuantity(quantity)),
                    () -> player.sendMessage(marketMessageFormatter.formatInvalidNumber())));
        } catch (MarketException refusal) {
            player.sendMessage(marketMessageFormatter.formatRefusal(refusal));
        }
    }

    /** {@code shop} est le shop tel qu'affiché à l'ouverture de l'échange : son prix est celui que le joueur a accepté. */
    private void trade(Player player, Shop shop, ItemQuantity quantity) {
        PlayerId playerId = new PlayerId(player.getUniqueId());
        MoneyValue displayedUnitPrice = shop.getTerms().unitPrice();
        try {
            ShopTrade done = shop.getTerms().isSelling()
                    ? shopTradeService.buy(playerId, shop.getId(), displayedUnitPrice, quantity)
                    : shopTradeService.sell(playerId, shop.getId(), displayedUnitPrice, quantity);
            player.sendMessage(shop.getTerms().isSelling() ? marketMessageFormatter.formatPurchase(done) : marketMessageFormatter.formatSale(done));
            shopDirectoryService.findShopByLocation(shop.getLocation()).ifPresent(shopDisplay::refresh);
        } catch (MarketException refusal) {
            player.sendMessage(marketMessageFormatter.formatTradeRefusal(refusal, playerId));
        }
    }
}
