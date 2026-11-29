package onl.tesseract.srp.common.adapter.userside.menu;

import dev.lone.itemsadder.api.CustomStack;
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
        return Optional.ofNullable(CustomStack.getInstance(button.getItemTag().value()))
                .map(CustomStack::getItemStack)
                .orElseThrow(() -> new IllegalStateException("Item de menu ItemsAdder introuvable : " + button));
    }
}
