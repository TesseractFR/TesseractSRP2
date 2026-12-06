package onl.tesseract.srp.market.adapter.userside.controller.dialog;

import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.inventory.ItemStack;

import java.time.Duration;

/**
 * Mise en page commune des formulaires du marché, pour qu'ils restent lisibles sur le fond flou du jeu : un titre en
 * gras, l'item en en-tête avec son icône, des lignes courtes « libellé : valeur » et des champs larges. Le texte reste
 * clair (libellés gris clair, valeurs blanches ou colorées) et aucune ligne ne sert de remplissage.
 */
public final class DialogLayout {
    /** Largeur des lignes et des champs : assez large pour qu'une ligne ne se coupe pas au milieu. */
    public static final int WIDTH = 300;
    /** Un bouton ne sert qu'une fois, pendant cinq minutes : un double clic n'achète ni ne vend deux fois. */
    public static final ClickCallback.Options ONE_USE = ClickCallback.Options.builder().uses(1).lifetime(Duration.ofMinutes(5)).build();
    private static final int HEADER_WIDTH = 260;

    private DialogLayout() {
    }

    /** @return un titre de formulaire, en gras */
    public static Component title(String text, TextColor color) {
        return Component.text(text, color, TextDecoration.BOLD);
    }

    /** @return l'en-tête : l'icône de l'item, avec son infobulle, et son nom à côté */
    public static DialogBody header(ItemStack icon, Component name) {
        return DialogBody.item(icon)
                .description(DialogBody.plainMessage(name, HEADER_WIDTH))
                .showTooltip(true)
                .build();
    }

    /** @return l'en-tête : l'icône de l'item, avec son nom et une seconde ligne à côté */
    public static DialogBody header(ItemStack icon, Component name, Component subtitle) {
        return header(icon, name.appendNewline().append(subtitle));
    }

    /** @return « libellé : valeur », le libellé en gris clair */
    public static Component labeled(String label, Component value) {
        return Component.text(label + " : ", NamedTextColor.GRAY).append(value);
    }

    /** @return une valeur en blanc */
    public static Component value(Object value) {
        return Component.text(String.valueOf(value), NamedTextColor.WHITE);
    }

    /** @return une ligne du corps du formulaire, sur toute la largeur */
    public static DialogBody line(Component content) {
        return DialogBody.plainMessage(content, WIDTH);
    }

    /** @return un champ de saisie sur toute la largeur, son libellé en blanc */
    public static TextDialogInput.Builder field(String key, String label) {
        return DialogInput.text(key, Component.text(label, NamedTextColor.WHITE)).width(WIDTH);
    }
}
