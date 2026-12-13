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
     * @return le bouton ItemsAdder du projet (flèches, retour, information), avec ce nom et cette description
     * @throws IllegalStateException si ItemsAdder ne connaît pas le bouton
     */
    private static ItemStack createCustomButtonIcon(CustomMenuButton button, Component name, List<Component> lore) {
        return createIcon(CustomMenuButtonItems.toItemStack(button), name, lore);
    }

    /** @return l'icône du retour au menu précédent */
    public static ItemStack createBackIcon() {
        return createCustomButtonIcon(CustomMenuButton.MENU_RETURN_BUTTON, Component.text("Retour", NamedTextColor.GOLD),
                new ItemLoreBuilder().action().append(text("Clique pour revenir", NamedTextColor.YELLOW)).newline().get());
    }

    /** @return le « i » bleu des menus du projet, avec la description du menu */
    public static ItemStack createInformationIcon(List<Component> lore) {
        return createCustomButtonIcon(CustomMenuButton.MENU_INFORMATION_BUTTON, Component.text("Informations", NamedTextColor.GOLD), lore);
    }

    /**
     * @param next      {@code true} pour la flèche de la page suivante
     * @param page      page affichée, à partir de 0
     * @param pageCount nombre de pages, au moins 1
     */
    public static ItemStack createPageIcon(boolean next, int page, int pageCount) {
        CustomMenuButton button = next ? CustomMenuButton.MENU_RIGHT_ARROW_BUTTON : CustomMenuButton.MENU_LEFT_ARROW_BUTTON;
        return createCustomButtonIcon(button, Component.text(next ? "Page suivante" : "Page précédente", NamedTextColor.GOLD),
                new ItemLoreBuilder()
                        .addField(text("Page"), text((page + 1) + " / " + pageCount, NamedTextColor.WHITE))
                        .newline()
                        .action().append(text("Clique pour changer de page", NamedTextColor.YELLOW)).newline()
                        .get());
    }
}
