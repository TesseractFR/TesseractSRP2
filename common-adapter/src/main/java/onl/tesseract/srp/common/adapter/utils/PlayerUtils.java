package onl.tesseract.srp.common.adapter.utils;

import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;

/**
 * Opérations courantes sur les joueurs Bukkit.
 */
public final class PlayerUtils {
    private PlayerUtils() {
    }

    /**
     * Renvoie le joueur derrière un acteur : le joueur lui-même, ou le tireur d'un projectile ; {@code null} si l'acteur n'est pas un joueur.
     */
    public static Player asPlayer(Object actor) {
        if (actor instanceof Player player) {
            return player;
        }
        if (actor instanceof Projectile projectile) {
            Object shooter = projectile.getShooter();
            if (shooter instanceof Player player) {
                return player;
            }
        }
        return null;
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

