package onl.tesseract.srp.market.adapter.userside.controller.event;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.adapter.userside.controller.chest.ShopContainers;
import onl.tesseract.srp.market.adapter.userside.controller.chest.ShopFinder;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ShopCreationDialog;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ShopFormInput;
import onl.tesseract.srp.market.adapter.userside.controller.display.ShopDisplay;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.exception.MarketException;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopMode;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopCreationService;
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
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * Création d'un shop. Un clic gauche accroupi avec un item en main sur un coffre ou un tonneau ordinaire ouvre le
 * formulaire de création : un simple clic gauche reste libre pour casser le coffre.
 */
@Component
public class ShopCreationListener implements Listener {
    private final ShopCreationService shopCreationService;
    private final ShopFinder shopFinder;
    private final ShopDisplay shopDisplay;
    private final MarketMessageFormatter marketMessageFormatter;

    public ShopCreationListener(ShopCreationService shopCreationService, ShopFinder shopFinder, ShopDisplay shopDisplay,
                                MarketMessageFormatter marketMessageFormatter) {
        this.shopCreationService = shopCreationService;
        this.shopFinder = shopFinder;
        this.shopDisplay = shopDisplay;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onContainerClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || event.getHand() != EquipmentSlot.HAND || !isCreationClick(event)
                || !ShopContainers.isShopContainer(block) || shopFinder.findShopOfContainer(block).isPresent()) {
            return;
        }
        event.setCancelled(true);
        openCreation(event.getPlayer(), block, event.getBlockFace());
    }

    /** Un clic gauche accroupi avec un item en main : un simple clic gauche reste libre pour casser le coffre. */
    private static boolean isCreationClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        return event.getAction() == Action.LEFT_CLICK_BLOCK && player.isSneaking()
                && !player.getInventory().getItemInMainHand().isEmpty();
    }

    /**
     * Le domaine ne connaît que le matériau : c'est ici, où l'on voit l'item en main, qu'on refuse un item enchanté, renommé
     * ou à effet, que le shop ne pourrait pas reconnaître dans son coffre.
     */
    private void openCreation(Player player, Block container, BlockFace clickedFace) {
        ItemStack heldItem = player.getInventory().getItemInMainHand();
        if (!heldItem.isSimilar(new ItemStack(heldItem.getType()))) {
            player.sendMessage(marketMessageFormatter.formatItemNotSimple());
            return;
        }
        findSignFace(container, clickedFace).ifPresentOrElse(signFace -> {
            MaterialName material = new MaterialName(heldItem.getType().name());
            ShopLocation location = ShopContainers.toShopLocation(container);
            player.showDialog(ShopCreationDialog.build(material, marketMessageFormatter,
                    (mode, input) -> createShop(player, container, signFace, location, material, mode, input),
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
                            ShopMode mode, ShopFormInput input) {
        try {
            Shop shop = shopCreationService.createShop(new PlayerId(player.getUniqueId()), location, material, input.toTerms(mode));
            ShopContainers.markShopContainer(container, shop.getId(), signFace);
            shopDisplay.placeSign(container, signFace, shop, input.signWood());
            shopDisplay.refresh(shop);
            player.sendMessage(marketMessageFormatter.formatShopCreated(shop));
        } catch (MarketException refusal) {
            player.sendMessage(marketMessageFormatter.formatRefusal(refusal));
        }
    }
}
