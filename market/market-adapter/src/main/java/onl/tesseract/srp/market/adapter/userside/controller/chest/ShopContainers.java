package onl.tesseract.srp.market.adapter.userside.controller.chest;

import onl.tesseract.srp.market.domain.model.shop.ShopId;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.Container;
import org.bukkit.block.DoubleChest;
import org.bukkit.block.Sign;
import org.bukkit.block.TileState;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Repère les conteneurs (coffres et tonneaux) et les pancartes de shop dans le monde. L'identifiant du shop est inscrit
 * dans les données du coffre où le shop a été créé et dans celles de sa pancarte : les protections, appelées très
 * souvent (entonnoirs, explosions), le lisent sans passer par la base. Agrandi en double coffre, le shop garde ce
 * coffre d'origine ; l'autre moitié est reconnue par le double coffre dont elle fait partie. Les lectures se font sans
 * copie du bloc ({@code getState(false)}) : elles reviennent à chaque transfert d'entonnoir du serveur.
 */
public final class ShopContainers {
    /** Clé de l'identifiant du shop, dans les données du coffre, de la pancarte et de l'item flottant. */
    public static final NamespacedKey SHOP_ID_KEY = NamespacedKey.fromString("srp:market_shop_id");
    /** Face du coffre d'origine qui porte la pancarte. */
    private static final NamespacedKey SIGN_FACE_KEY = NamespacedKey.fromString("srp:market_sign_face");

    /** Les quatre côtés d'un bloc, où se pose une pancarte et où un coffre se colle à un autre. */
    public static final List<BlockFace> SIDES = List.of(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST);

    private ShopContainers() {
    }

    /** @return {@code true} si le bloc est un coffre ou un coffre piégé, les seuls conteneurs qui deviennent doubles */
    public static boolean isChest(Block block) {
        return block.getType() == Material.CHEST || block.getType() == Material.TRAPPED_CHEST;
    }

    /** @return {@code true} si le bloc peut porter un shop : un coffre, un coffre piégé ou un tonneau */
    public static boolean isShopContainer(Block block) {
        return isChest(block) || block.getType() == Material.BARREL;
    }

    /** @return le coffre d'origine du shop : ce bloc, ou l'autre moitié du double coffre dont il fait partie */
    public static Optional<Block> findShopContainer(Block block) {
        if (!isShopContainer(block)) {
            return Optional.empty();
        }
        if (findStoredShopId(block).isPresent()) {
            return Optional.of(block);
        }
        return findOtherHalf(block).filter(otherHalf -> findStoredShopId(otherHalf).isPresent());
    }

    /** @return le coffre d'origine du shop dont l'inventaire est celui-ci, coffre simple ou double */
    public static Optional<Block> findShopContainer(InventoryHolder holder) {
        return switch (holder) {
            case DoubleChest doubleChest -> Stream.of(doubleChest.getLeftSide(), doubleChest.getRightSide())
                    .filter(Chest.class::isInstance)
                    .map(side -> findShopContainer(((Chest) side).getBlock()))
                    .flatMap(Optional::stream)
                    .findFirst();
            case Container container -> findShopContainer(container.getBlock());
            case null, default -> Optional.empty();
        };
    }

    /** @return l'identifiant du shop de ce coffre ou de son double coffre, ou {@link Optional#empty()} s'il n'en est pas un */
    public static Optional<ShopId> findShopId(Block block) {
        return findShopContainer(block).flatMap(ShopContainers::findStoredShopId);
    }

    /** @return l'identifiant du shop de cette pancarte, ou {@link Optional#empty()} si ce n'est pas une pancarte de shop */
    public static Optional<ShopId> findSignShopId(Block block) {
        return block.getState(false) instanceof Sign ? findStoredShopId(block) : Optional.empty();
    }

    /** @return l'autre moitié du double coffre dont fait partie ce coffre, ou {@link Optional#empty()} pour un coffre simple */
    public static Optional<Block> findOtherHalf(Block block) {
        if (!(block.getState(false) instanceof Chest chest) || !(chest.getInventory().getHolder(false) instanceof DoubleChest doubleChest)) {
            return Optional.empty();
        }
        return Stream.of(doubleChest.getLeftSide(), doubleChest.getRightSide())
                .filter(Chest.class::isInstance)
                .map(side -> ((Chest) side).getBlock())
                .filter(half -> !half.equals(block))
                .findFirst();
    }

    /** @return la pancarte du shop posée sur son coffre d'origine, ou {@link Optional#empty()} si elle a disparu */
    public static Optional<Block> findSign(Block shopContainer) {
        if (!(shopContainer.getState(false) instanceof TileState state)) {
            return Optional.empty();
        }
        Optional<ShopId> shopId = findStoredShopId(shopContainer);
        return Optional.ofNullable(state.getPersistentDataContainer().get(SIGN_FACE_KEY, PersistentDataType.STRING))
                .map(face -> shopContainer.getRelative(BlockFace.valueOf(face)))
                .filter(sign -> shopId.isPresent() && findSignShopId(sign).equals(shopId));
    }

    /** Inscrit l'identifiant du shop dans son coffre d'origine, avec la face qui porte sa pancarte. */
    public static void markShopContainer(Block containerBlock, ShopId shopId, BlockFace signFace) {
        if (containerBlock.getState() instanceof Container container) {
            container.getPersistentDataContainer().set(SHOP_ID_KEY, PersistentDataType.LONG, shopId.value());
            container.getPersistentDataContainer().set(SIGN_FACE_KEY, PersistentDataType.STRING, signFace.name());
            container.update();
        }
    }

    /** Inscrit l'identifiant du shop dans sa pancarte. */
    public static void markShopSign(Sign sign, ShopId shopId) {
        sign.getPersistentDataContainer().set(SHOP_ID_KEY, PersistentDataType.LONG, shopId.value());
    }

    /** Efface l'identifiant du shop du coffre, qui redevient un coffre ordinaire. */
    public static void unmarkShopContainer(Block containerBlock) {
        if (containerBlock.getState() instanceof Container container) {
            container.getPersistentDataContainer().remove(SHOP_ID_KEY);
            container.getPersistentDataContainer().remove(SIGN_FACE_KEY);
            container.update();
        }
    }

    /** @return la position du coffre, au sens du domaine */
    public static ShopLocation toShopLocation(Block block) {
        return new ShopLocation(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
    }

    /** @return le bloc du monde à cette position, ou {@link Optional#empty()} si son monde n'est pas chargé */
    public static Optional<Block> findBlock(ShopLocation location) {
        return Optional.ofNullable(Bukkit.getWorld(location.world()))
                .map(world -> world.getBlockAt(location.x(), location.y(), location.z()));
    }

    private static Optional<ShopId> findStoredShopId(Block block) {
        if (!(block.getState(false) instanceof TileState state)) {
            return Optional.empty();
        }
        return Optional.ofNullable(state.getPersistentDataContainer().get(SHOP_ID_KEY, PersistentDataType.LONG)).map(ShopId::new);
    }
}
