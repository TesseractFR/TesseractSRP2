package onl.tesseract.srp.common.adapter.player;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

/** Libère l'emplacement de plastron d'un joueur, par exemple avant de lui équiper des élytres. */
public final class ChestplateSlotFreer {

    private ChestplateSlotFreer() {
    }

    /**
     * Tente de libérer l'emplacement de plastron en ajoutant la pièce à l'inventaire du joueur.
     *
     * @param player joueur concerné
     * @return {@code true} si l'emplacement était vide ou si l'inventaire a pu recevoir le plastron,
     *         {@code false} si l'inventaire est plein
     */
    public static boolean tryFree(Player player) {
        ItemStack chestplate = player.getInventory().getChestplate();
        if (chestplate == null) {
            return true;
        }
        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(chestplate);
        return leftovers.isEmpty();
    }
}
