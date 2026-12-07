package onl.tesseract.srp.market.adapter.serverside.bukkit;

import onl.tesseract.srp.common.adapter.inventory.VanillaInventory;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.adapter.mapper.MaterialMapper;
import onl.tesseract.srp.market.domain.port.serverside.PlayerInventoryPort;
import org.bukkit.Bukkit;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Lit et modifie les items vanilla simples de l'inventaire d'un joueur connecté. */
@Component
public class BukkitPlayerInventoryPort implements PlayerInventoryPort {

    @Override
    public ItemQuantity countItems(PlayerId player, MaterialName material) {
        return new ItemQuantity(getInventory(player).count(MaterialMapper.toMaterial(material)));
    }

    @Override
    public ItemQuantity getFreeSpace(PlayerId player, MaterialName material) {
        return new ItemQuantity(getInventory(player).getFreeSpace(MaterialMapper.toMaterial(material)));
    }

    @Override
    public void removeItems(PlayerId player, MaterialName material, ItemQuantity quantity) {
        getInventory(player).remove(MaterialMapper.toMaterial(material), quantity.value());
    }

    @Override
    public void giveItems(PlayerId player, MaterialName material, ItemQuantity quantity) {
        getInventory(player).add(MaterialMapper.toMaterial(material), quantity.value());
    }

    private static VanillaInventory getInventory(PlayerId player) {
        return Optional.ofNullable(Bukkit.getPlayer(player.value()))
                .map(onlinePlayer -> new VanillaInventory(onlinePlayer.getInventory()))
                .orElseThrow(() -> new IllegalStateException("Le joueur " + player.value() + " n'est pas connecté"));
    }
}
