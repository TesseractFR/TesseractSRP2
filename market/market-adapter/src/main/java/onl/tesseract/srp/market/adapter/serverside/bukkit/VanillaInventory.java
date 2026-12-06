package onl.tesseract.srp.market.adapter.serverside.bukkit;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * Opérations sur les items vanilla simples d'un inventaire Bukkit : un matériau sans aucune donnée. Un objet du
 * même matériau qui porte un enchantement, un nom ou un effet n'est ni compté, ni retiré.
 */
public class VanillaInventory {
    private final Inventory inventory;

    public VanillaInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    /** @return nombre d'items simples de ce matériau */
    public int count(Material material) {
        int count = 0;
        for (ItemStack stack : inventory.getStorageContents()) {
            if (isSimple(stack, material)) {
                count += stack.getAmount();
            }
        }
        return count;
    }

    /** @return nombre d'items simples de ce matériau que l'inventaire peut encore recevoir */
    public int getFreeSpace(Material material) {
        int freeSpace = 0;
        for (ItemStack stack : inventory.getStorageContents()) {
            if (stack == null || stack.getType().isAir()) {
                freeSpace += material.getMaxStackSize();
            } else if (isSimple(stack, material)) {
                freeSpace += material.getMaxStackSize() - stack.getAmount();
            }
        }
        return freeSpace;
    }

    /** Retire les items simples de ce matériau. L'appelant vérifie au préalable qu'ils y sont. */
    public void remove(Material material, int quantity) {
        int remaining = quantity;
        ItemStack[] contents = inventory.getStorageContents();
        for (int slot = 0; slot < contents.length && remaining > 0; slot++) {
            ItemStack stack = contents[slot];
            if (isSimple(stack, material)) {
                int taken = Math.min(remaining, stack.getAmount());
                stack.setAmount(stack.getAmount() - taken);
                remaining -= taken;
            }
        }
        inventory.setStorageContents(contents);
    }

    /** Ajoute les items simples de ce matériau. L'appelant vérifie au préalable que l'inventaire a la place. */
    public void add(Material material, int quantity) {
        int remaining = quantity;
        while (remaining > 0) {
            int stackSize = Math.min(remaining, material.getMaxStackSize());
            inventory.addItem(new ItemStack(material, stackSize));
            remaining -= stackSize;
        }
    }

    private static boolean isSimple(ItemStack stack, Material material) {
        return stack != null && stack.isSimilar(new ItemStack(material));
    }
}
