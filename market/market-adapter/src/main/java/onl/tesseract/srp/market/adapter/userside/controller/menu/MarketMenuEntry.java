package onl.tesseract.srp.market.adapter.userside.controller.menu;

import lombok.NonNull;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;

/**
 * Élément paginé d'un menu du marché : son icône, et l'action d'un clic selon son type (gauche, droit...).
 *
 * @param icon    l'item affiché
 * @param onClick l'action du clic
 */
public record MarketMenuEntry(@NonNull ItemStack icon, @NonNull Consumer<ClickType> onClick) {
}
