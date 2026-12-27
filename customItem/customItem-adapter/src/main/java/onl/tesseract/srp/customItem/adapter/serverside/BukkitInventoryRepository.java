package onl.tesseract.srp.customItem.adapter.serverside;

import onl.tesseract.lib.util.InventoryUtil;
import onl.tesseract.lib.util.Pair;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.customitem.domain.model.CustomItem;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.model.PartialCustomItem;
import onl.tesseract.srp.customitem.domain.port.serverside.InventoryRepository;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Component
public class BukkitInventoryRepository implements InventoryRepository {
    private final CustomItemstackMapper itemstackMapper;

    public BukkitInventoryRepository(CustomItemstackMapper itemstackMapper) {
        this.itemstackMapper = itemstackMapper;
    }

    public PlayerInventory getPlayerInventory(UUID playerId) {
        Player player = Bukkit.getPlayer(playerId);
        if (player == null) {
            throw new IllegalArgumentException("Player not found");
        }
        return player.getInventory();
    }


    @Override
    public int getCustomQuantity(UUID player, CustomItem customItem) {
        return InventoryUtil.countItems(getPlayerInventory(player), itemStack -> isSameCustomItem(itemStack, customItem));
    }

    @Override
    public int getVanillaQuantity(UUID player, MaterialName materialName) {
        AtomicInteger count = new AtomicInteger();
        PlayerInventory inventory = getPlayerInventory(player);
        Material material = Material.valueOf(materialName.value());
        inventory.forEach(itemStack -> {
            if (itemStack == null) return;
            if (material.equals(itemStack.getType()) && !isCustomItem(itemStack)) {
                count.addAndGet(itemStack.getAmount());
            }
        });
        return count.get();
    }

    @Override
    public void removeCustomItem(UUID player, CustomItem customItem, int amount) {
        InventoryUtil.removeItems(getPlayerInventory(player), itemStack -> isSameCustomItem(itemStack, customItem), amount);
    }

    @Override
    public void removeVanillaItem(UUID player, MaterialName materialName, int amount) {
        ItemStack refItem = new ItemStack(Material.valueOf(materialName.value()));
        InventoryUtil.removeItems(getPlayerInventory(player), refItem::isSimilar, amount);
    }

    @Override
    public void addCustomItem(UUID player, CustomItem customItem, int amount) {
        PlayerInventory inventory = getPlayerInventory(player);
        ItemStack refItem = itemstackMapper.toItemStack(customItem);
        addItemStack(inventory, refItem, amount);

    }

    @Override
    public void addVanillaItem(UUID player, MaterialName materialName, int amount) {
        PlayerInventory inventory = getPlayerInventory(player);
        ItemStack refItem = new ItemStack(Material.valueOf(materialName.value()));
        addItemStack(inventory, refItem, amount);
    }

    @Override
    public Map<PartialCustomItem, ItemQuantity> getItemQuantities(PlayerId playerId) {
        PlayerInventory inventory = getPlayerInventory(playerId.value());
        return Arrays.stream(inventory.getContents())
                .filter(Objects::nonNull)
                .filter(this::isCustomItem)
                .collect(Collectors.toMap(this::getPartialCustomItem,
                        itemStack -> new ItemQuantity(itemStack.getAmount()),
                        ItemQuantity::add));
    }

    /**
     * Un item custom est reconnu par son matériau et sa qualité. Le nom affiché et la description n'en font pas
     * partie : ils changent si le joueur renomme l'item ou si sa valeur est modifiée.
     */
    private boolean isSameCustomItem(ItemStack itemStack, CustomItem customItem) {
        return isCustomItem(itemStack)
                && getPartialCustomItem(itemStack).equals(new PartialCustomItem(customItem.material().name(), customItem.quality()));
    }

    private PartialCustomItem getPartialCustomItem(ItemStack itemStack) {
        Pair<MaterialName, Quality> customItemData = itemstackMapper.getCustomItemData(itemStack);
        return new PartialCustomItem(customItemData.getLeft(),customItemData.getRight());

    }


    private void addItemStack(PlayerInventory inventory, ItemStack refItem, int amount) {
        while (amount > 0) {
            int stackSize = Math.min(amount, refItem.getMaxStackSize());
            inventory.addItem(refItem.asQuantity(stackSize));
            amount -= stackSize;
        }
    }


    public boolean isCustomItem(ItemStack itemStack) {
        return itemstackMapper.isCustom(itemStack);
    }
}
