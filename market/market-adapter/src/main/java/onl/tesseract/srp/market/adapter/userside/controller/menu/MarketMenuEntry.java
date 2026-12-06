package onl.tesseract.srp.market.adapter.userside.controller.menu;

import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * Élément paginé d'un menu du marché : son icône, et l'action d'un clic selon son type (gauche, droit...).
 *
 * @param icon    l'item affiché
 * @param onClick l'action du clic
 */
public record MarketMenuEntry(ItemStack icon, Consumer<ClickType> onClick) {

    public MarketMenuEntry {
        Objects.requireNonNull(icon);
        Objects.requireNonNull(onClick);
    }

    /** @return un élément qui fait la même chose quel que soit le clic */
    public static MarketMenuEntry of(ItemStack icon, Runnable onClick) {
        return new MarketMenuEntry(icon, click -> onClick.run());
    }
}
