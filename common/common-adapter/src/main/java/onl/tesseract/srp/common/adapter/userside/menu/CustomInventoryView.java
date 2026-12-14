package onl.tesseract.srp.common.adapter.userside.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CustomInventoryView implements InventoryView {

    private final Inventory bottomInventory;
    private final Inventory topInventory;
    private final HumanEntity player;
    private Component title;

    public CustomInventoryView(Inventory bottomInventory, Inventory topInventory, HumanEntity player, Component title) {
        this.bottomInventory = bottomInventory;
        this.topInventory = topInventory;
        this.player = player;
        this.title = title;
    }

    @Override
    public Inventory getTopInventory() {
        return topInventory;
    }

    @Override
    public Inventory getBottomInventory() {
        return bottomInventory;
    }

    @Override
    public HumanEntity getPlayer() {
        return player;
    }

    @Override
    public InventoryType getType() {
        return InventoryType.CHEST;
    }

    @Override
    public void setItem(int slot, ItemStack item) {
        if (slot < topInventory.getSize()) {
            topInventory.setItem(slot, item);
        } else {
            bottomInventory.setItem(slot, item);
        }
    }

    @Override
    public ItemStack getItem(int slot) {
        if (slot < 0) {
            return null;
        } else if (slot < topInventory.getSize()) {
            return topInventory.getItem(slot);
        } else {
            return bottomInventory.getItem(convertSlot(slot));
        }
    }

    @Override
    public void setCursor(ItemStack item) {
        player.setItemOnCursor(item);
    }

    @Override
    public ItemStack getCursor() {
        return player.getItemOnCursor();
    }

    @Override
    public Inventory getInventory(int rawSlot) {
        if (rawSlot < 0) {
            return null;
        } else if (rawSlot < topInventory.getSize()) {
            return topInventory;
        } else if (rawSlot < topInventory.getSize() + bottomInventory.getSize()) {
            return bottomInventory;
        }
        return null;
    }

    @Override
    public int convertSlot(int rawSlot) {
        if (getInventory(rawSlot) == topInventory) {
            return rawSlot;
        } else if (getInventory(rawSlot) == bottomInventory) {
            int bottomSlot = rawSlot - topInventory.getSize();
            if (bottomSlot >= 27 && bottomSlot <= 35) {
                return bottomSlot - 27;
            }
            return bottomSlot + 9;
        }
        return -1;
    }

    @Override
    public InventoryType.SlotType getSlotType(int slot) {
        return InventoryType.SlotType.CONTAINER;
    }

    @Override
    public void open() {
        // Volontairement vide
    }

    @Override
    public void close() {
        player.closeInventory();
    }

    @Override
    public int countSlots() {
        return topInventory.getSize() + bottomInventory.getSize();
    }

    @Override
    public boolean setProperty(Property prop, int value) {
        return false;
    }

    @Override
    public @NotNull Component title() {
        return title;
    }

    @Deprecated
    @Override
    public String getTitle() {
        return LegacyComponentSerializer.legacySection().serialize(title);
    }

    @Deprecated
    @Override
    public String getOriginalTitle() {
        return getTitle();
    }

    @Deprecated
    @Override
    public void setTitle(String title) {
        this.title = LegacyComponentSerializer.legacySection().deserialize(title);
    }

    @Override
    public @Nullable MenuType getMenuType() {
        return null;
    }
}

