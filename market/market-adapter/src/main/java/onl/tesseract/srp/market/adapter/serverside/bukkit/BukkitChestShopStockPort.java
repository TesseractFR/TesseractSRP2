package onl.tesseract.srp.market.adapter.serverside.bukkit;

import onl.tesseract.srp.common.adapter.inventory.VanillaInventory;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.adapter.mapper.MaterialMapper;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopStockPort;
import org.bukkit.Bukkit;
import org.bukkit.block.Container;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Lit et modifie le contenu du coffre d'un shop, tout le double coffre s'il a été agrandi. Un coffre disparu se comporte comme un coffre vide et plein :
 * le shop ne vend ni ne rachète plus rien, en attendant que sa suppression soit traitée.
 */
@Component
public class BukkitChestShopStockPort implements ShopStockPort {
    private static final ItemQuantity NO_ITEM = new ItemQuantity(0);

    @Override
    public ItemQuantity countItems(ShopLocation location, MaterialName material) {
        return findInventory(location).map(inventory -> new ItemQuantity(inventory.count(MaterialMapper.toMaterial(material)))).orElse(NO_ITEM);
    }

    @Override
    public ItemQuantity getFreeSpace(ShopLocation location, MaterialName material) {
        return findInventory(location).map(inventory -> new ItemQuantity(inventory.getFreeSpace(MaterialMapper.toMaterial(material)))).orElse(NO_ITEM);
    }

    @Override
    public void removeItems(ShopLocation location, MaterialName material, ItemQuantity quantity) {
        findInventory(location).ifPresent(inventory -> inventory.remove(MaterialMapper.toMaterial(material), quantity.value()));
    }

    @Override
    public void addItems(ShopLocation location, MaterialName material, ItemQuantity quantity) {
        findInventory(location).ifPresent(inventory -> inventory.add(MaterialMapper.toMaterial(material), quantity.value()));
    }

    private static Optional<VanillaInventory> findInventory(ShopLocation location) {
        return Optional.ofNullable(Bukkit.getWorld(location.world()))
                .map(world -> world.getBlockAt(location.x(), location.y(), location.z()).getState())
                .filter(Container.class::isInstance)
                .map(state -> new VanillaInventory(((Container) state).getInventory()));
    }
}
