package onl.tesseract.srp.common.adapter.utils;

import org.bukkit.entity.Player;

/**
 * Opérations courantes sur les joueurs Bukkit.
 */
public final class PlayerUtils {
    private PlayerUtils() {
    }


    /**
     * Tente de libérer l'emplacement de plastron en déplaçant la pièce dans l'inventaire.
     * @return {@code true} si l'emplacement est libre ou l'était déjà, {@code false} si l'inventaire est plein
     */
    public static boolean tryFreeChestplateSlot(Player player) {
        org.bukkit.inventory.ItemStack chestplate = player.getInventory().getChestplate();
        if (chestplate == null) {
            return true;
        }
        java.util.Map<Integer, org.bukkit.inventory.ItemStack> leftovers = player.getInventory().addItem(chestplate);
        return leftovers.isEmpty();
    }
}

