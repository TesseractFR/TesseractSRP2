package onl.tesseract.srp.common.adapter.userside.menu;

import dev.lone.itemsadder.api.CustomStack;
import onl.tesseract.srp.common.domain.model.ItemTag;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;

/** Charge depuis ItemsAdder l'objet graphique d'un bouton de menu. */
public final class CustomMenuButtonItems {

    private CustomMenuButtonItems() {
    }

    /**
     * Renvoie l'objet ItemsAdder qui représente le bouton.
     *
     * @param button bouton de menu
     * @return l'objet du bouton, jamais vide
     * @throws IllegalStateException si ItemsAdder ne connaît pas le tag du bouton
     *                               (pack de ressources incomplet ou tag mal écrit)
     */
    public static ItemStack toItemStack(CustomMenuButton button) {
        return toItemStack(button.getItemTag());
    }

    /**
     * Renvoie l'objet ItemsAdder d'un élément de menu dont le tag est composé, comme les flèches d'un arbre.
     *
     * @param itemTag tag ItemsAdder de l'élément
     * @return l'objet, jamais vide
     * @throws IllegalStateException si ItemsAdder ne connaît pas ce tag
     */
    public static ItemStack toItemStack(ItemTag itemTag) {
        return Optional.ofNullable(CustomStack.getInstance(itemTag.value()))
                .map(CustomStack::getItemStack)
                .orElseThrow(() -> new IllegalStateException("Item de menu ItemsAdder introuvable : " + itemTag.value()));
    }
}
