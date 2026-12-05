package onl.tesseract.srp.market.adapter.userside.controller.display;

import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.market.adapter.serverside.bukkit.MaterialMapper;
import net.kyori.adventure.text.Component;
import onl.tesseract.srp.market.adapter.userside.controller.chest.ShopContainers;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopId;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopTradeService;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Sign;
import org.bukkit.block.data.type.WallSign;
import org.bukkit.block.sign.Side;
import org.bukkit.block.sign.SignSide;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.Optional;

/**
 * Montre un shop sans rien faire flotter de lisible au-dessus : une pancarte cirée contre le conteneur (ce que fait le
 * shop, l'item, le prix unitaire et le stock), dans le bois choisi par son propriétaire, et l'item posé dessus, qui
 * tourne sur lui-même comme un item au sol. L'item flottant et la pancarte portent l'identifiant du shop, pour être
 * retrouvés à chaque mise à jour.
 */
@org.springframework.stereotype.Component
public class ShopDisplay {
    /** L'item repose juste au-dessus du couvercle d'un coffre, plus bas qu'un bloc entier. */
    private static final double CHEST_ITEM_HEIGHT = 0.95;
    /** Un tonneau est un bloc entier : l'item repose un peu plus haut. */
    private static final double BARREL_ITEM_HEIGHT = 1.05;
    private static final double SEARCH_RADIUS = 1.5;

    private final ShopTradeService shopTradeService;
    private final MarketMessageFormatter marketMessageFormatter;

    public ShopDisplay(ShopTradeService shopTradeService, MarketMessageFormatter marketMessageFormatter) {
        this.shopTradeService = shopTradeService;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    /** Pose la pancarte du shop contre la face {@code signFace} de son conteneur, si la place est libre. */
    public void placeSign(Block shopContainer, BlockFace signFace, Shop shop, SignWood wood) {
        Block signBlock = shopContainer.getRelative(signFace);
        if (signBlock.isEmpty()) {
            buildSign(signBlock, signFace, shop, wood);
        }
    }

    /** Change le bois de la pancarte du shop, en gardant sa place et son texte. */
    public void changeSignWood(Shop shop, SignWood wood) {
        findBlock(shop.getLocation()).flatMap(ShopContainers::findSign).ifPresent(signBlock -> {
            if (signBlock.getType() != wood.getWallSign() && signBlock.getBlockData() instanceof WallSign data) {
                BlockFace facing = data.getFacing();
                signBlock.setType(Material.AIR, false);
                buildSign(signBlock, facing, shop, wood);
            }
        });
        refresh(shop);
    }

    /** @return le bois de la pancarte du shop, ou {@link Optional#empty()} si elle a disparu */
    public Optional<SignWood> findSignWood(Shop shop) {
        return findBlock(shop.getLocation()).flatMap(ShopContainers::findSign).flatMap(sign -> SignWood.findByWallSign(sign.getType()));
    }

    /** Met à jour la pancarte et l'item flottant, après la création, une transaction ou un changement de conditions. */
    public void refresh(Shop shop) {
        findBlock(shop.getLocation()).ifPresent(shopContainer -> {
            ShopContainers.findSign(shopContainer).ifPresent(sign -> writeSign(sign, shop));
            removeFloatingItems(shopContainer, shop.getId());
            double height = shopContainer.getType() == Material.BARREL ? BARREL_ITEM_HEIGHT : CHEST_ITEM_HEIGHT;
            Location center = findCenter(shopContainer).add(0, height, 0);
            center.getWorld().dropItem(center, new ItemStack(MaterialMapper.toMaterial(shop.getMaterial())), item -> prepareFloatingItem(item, shop));
        });
    }

    /** Retire la pancarte et l'item flottant, quand le shop est supprimé. */
    public void remove(ShopId shopId, ShopLocation location) {
        findBlock(location).ifPresent(shopContainer -> {
            ShopContainers.findSign(shopContainer).ifPresent(sign -> sign.setType(Material.AIR, false));
            removeFloatingItems(shopContainer, shopId);
        });
    }

    /** @return {@code true} si l'entité est l'item flottant d'un shop, qu'aucun joueur, mob ni entonnoir ne ramasse */
    public static boolean isFloatingItem(Item item) {
        return item.getPersistentDataContainer().has(ShopContainers.SHOP_ID_KEY, PersistentDataType.LONG);
    }

    private void buildSign(Block signBlock, BlockFace signFace, Shop shop, SignWood wood) {
        signBlock.setType(wood.getWallSign(), false);
        WallSign data = (WallSign) signBlock.getBlockData();
        data.setFacing(signFace);
        signBlock.setBlockData(data, false);
        if (signBlock.getState() instanceof Sign sign) {
            ShopContainers.markSign(sign, shop.getId());
            sign.setWaxed(true);
            sign.update();
        }
    }

    private void writeSign(Block signBlock, Shop shop) {
        if (!(signBlock.getState() instanceof Sign sign)) {
            return;
        }
        ItemQuantity available = shopTradeService.getAvailableQuantity(shop.getId());
        boolean darkWood = SignWood.findByWallSign(signBlock.getType()).map(SignWood::isDark).orElse(false);
        List<Component> lines = marketMessageFormatter.formatSignLines(shop, available, darkWood);
        SignSide front = sign.getSide(Side.FRONT);
        for (int index = 0; index < lines.size(); index++) {
            front.line(index, lines.get(index));
        }
        sign.update();
    }

    private static void prepareFloatingItem(Item item, Shop shop) {
        item.setPickupDelay(Integer.MAX_VALUE);
        item.setCanPlayerPickup(false);
        item.setCanMobPickup(false);
        item.setUnlimitedLifetime(true);
        item.setWillAge(false);
        item.setGravity(false);
        item.setVelocity(new Vector());
        item.setInvulnerable(true);
        item.setPersistent(true);
        item.getPersistentDataContainer().set(ShopContainers.SHOP_ID_KEY, PersistentDataType.LONG, shop.getId().value());
    }

    /** Seuls les items de ce shop : le rayon de recherche atteint aussi l'item d'un shop collé à celui-ci. */
    private static void removeFloatingItems(Block shopContainer, ShopId shopId) {
        Location center = findCenter(shopContainer);
        center.getWorld().getNearbyEntitiesByType(Item.class, center, SEARCH_RADIUS).stream()
                .filter(item -> isFloatingItemOf(item, shopId))
                .forEach(Item::remove);
    }

    private static boolean isFloatingItemOf(Item item, ShopId shopId) {
        return Long.valueOf(shopId.value()).equals(item.getPersistentDataContainer().get(ShopContainers.SHOP_ID_KEY, PersistentDataType.LONG));
    }

    /** @return le centre du conteneur, ou du double coffre s'il a été agrandi */
    private static Location findCenter(Block shopContainer) {
        Location center = shopContainer.getLocation().add(0.5, 0, 0.5);
        return ShopContainers.findOtherHalf(shopContainer)
                .map(otherHalf -> center.add(otherHalf.getLocation().add(0.5, 0, 0.5)).multiply(0.5))
                .orElse(center);
    }

    private static Optional<Block> findBlock(ShopLocation location) {
        return Optional.ofNullable(Bukkit.getWorld(location.world()))
                .map(world -> world.getBlockAt(location.x(), location.y(), location.z()));
    }
}
