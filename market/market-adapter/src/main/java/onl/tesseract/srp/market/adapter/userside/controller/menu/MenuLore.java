package onl.tesseract.srp.market.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;

/**
 * Lignes de description des boutons des menus du marché, dans le style des menus de contrats et de commissions :
 * nom en or, lignes grises à puces, valeurs en couleur, puis l'action en jaune après une ligne vide.
 */
public final class MenuLore {
    private static final String BULLET = "• ";
    private static final String ACTION = "» ";

    private MenuLore() {
    }

    /** @return le nom d'un bouton, en or */
    public static Component name(String text) {
        return plain(text, NamedTextColor.GOLD);
    }

    /** @return un sous-titre en or, pour séparer les parties d'une description */
    public static Component section(String text) {
        return plain(text, NamedTextColor.GOLD);
    }

    /** @return une ligne d'explication grise */
    public static Component text(String text) {
        return plain(text, NamedTextColor.GRAY);
    }

    /** @return une ligne grise à puce */
    public static Component bullet(String text) {
        return plain(BULLET + text, NamedTextColor.GRAY);
    }

    /** @return une ligne à puce « libellé : valeur », la valeur gardant sa couleur */
    public static Component value(String label, Component value) {
        return plain(BULLET + label + " : ", NamedTextColor.GRAY).append(value);
    }

    /** @return une ligne à puce « libellé : valeur », la valeur dans la couleur donnée */
    public static Component value(String label, String value, TextColor valueColor) {
        return value(label, Component.text(value, valueColor));
    }

    /** @return l'action du clic, en jaune, par exemple « » Clique pour acheter » */
    public static Component action(String text) {
        return plain(ACTION + text, NamedTextColor.YELLOW);
    }

    /** @return une ligne d'alerte rouge, par exemple quand une action n'est pas possible */
    public static Component warning(String text) {
        return plain(text, NamedTextColor.RED);
    }

    private static Component plain(String text, TextColor color) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, false);
    }
}
