package onl.tesseract.srp.market.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButton;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButtonItems;
import org.bukkit.inventory.ItemStack;

import java.util.List;

import static net.kyori.adventure.text.Component.text;

/** Icônes communes des menus du marché : les boutons ItemsAdder du projet, et les items nommés sans italique. */
public final class MarketMenuIcons {

    private MarketMenuIcons() {
    }

    /** @return une copie de {@code base} avec ce nom et ces lignes de description, sans l'italique par défaut */
    public static ItemStack createIcon(ItemStack base, Component name, List<Component> lore) {
        ItemStack icon = base.clone();
        icon.editMeta(meta -> {
            meta.displayName(name.decoration(TextDecoration.ITALIC, false));
            meta.lore(lore.stream().map(line -> line.decoration(TextDecoration.ITALIC, false)).toList());
        });
        return icon;
    }

    /**
     * @return le bouton ItemsAdder du projet (retour, fermeture, information), avec ce nom et cette description
     * @throws IllegalStateException si ItemsAdder ne connaît pas le bouton
     */
    private static ItemStack createCustomButtonIcon(CustomMenuButton button, Component name, List<Component> lore) {
        return createIcon(CustomMenuButtonItems.toItemStack(button), name, lore);
    }

    /** @return l'icône du retour au menu précédent */
    public static ItemStack createBackIcon() {
        return createCustomButtonIcon(CustomMenuButton.JOB_MENU_BACK_BUTTON, Component.text("Retour", NamedTextColor.GOLD),
                new ItemLoreBuilder().action().append(text("Clique pour revenir", NamedTextColor.YELLOW)).newline().get());
    }

    /** @return l'icône qui ferme le menu */
    public static ItemStack createCloseIcon() {
        return createCustomButtonIcon(CustomMenuButton.JOB_MENU_CLOSE_BUTTON, Component.text("Fermer", NamedTextColor.GOLD),
                new ItemLoreBuilder().action().append(text("Clique pour fermer", NamedTextColor.YELLOW)).newline().get());
    }

    /** @return le « i » doré des menus du marché, avec la description du menu */
    public static ItemStack createInformationIcon(List<Component> lore) {
        return createCustomButtonIcon(CustomMenuButton.JOB_MENU_INFORMATION_BUTTON, Component.text("Informations", NamedTextColor.GOLD), lore);
    }
}
