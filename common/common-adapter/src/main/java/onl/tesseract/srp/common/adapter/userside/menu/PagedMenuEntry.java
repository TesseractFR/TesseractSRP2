package onl.tesseract.srp.common.adapter.userside.menu;

import lombok.NonNull;
import org.bukkit.inventory.ItemStack;

/**
 * Élément d'un {@link PagedMenu} : son icône, et l'action d'un clic.
 *
 * @param icon    l'item affiché
 * @param onClick l'action du clic
 */
public record PagedMenuEntry(@NonNull ItemStack icon, @NonNull Runnable onClick) {
}
