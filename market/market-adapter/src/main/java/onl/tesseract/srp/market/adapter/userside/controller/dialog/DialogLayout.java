package onl.tesseract.srp.market.adapter.userside.controller.dialog;

import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.inventory.ItemStack;

import java.time.Duration;
import java.util.List;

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

    private DialogLayout() {
    }

    /** @return un titre de formulaire, en gras */
    public static Component title(String text, TextColor color) {
        return Component.text(text, color, TextDecoration.BOLD);
    }

    /**
     * Le client espace chaque élément du corps d'un formulaire, et centre le texte d'une description dans toute sa
     * largeur, loin de l'icône. L'icône est donc seule sur sa ligne, puis le nom et le détail forment un seul bloc.
     *
     * @param details lignes sous le nom, une ligne vide les en sépare
     * @return le corps du formulaire : l'icône de l'item, avec son infobulle, puis son nom et le détail
     */
    public static List<DialogBody> body(ItemStack icon, Component name, Component... details) {
        Component text = details.length == 0
                ? name
                : name.appendNewline().appendNewline().append(Component.join(JoinConfiguration.newlines(), details));
        return List.of(DialogBody.item(icon).showTooltip(true).build(), DialogBody.plainMessage(text, WIDTH));
    }

    /** @return « libellé : valeur », le libellé en gris clair */
    public static Component labeled(String label, Component value) {
        return Component.text(label + " : ", NamedTextColor.GRAY).append(value);
    }

    /** @return un nombre en blanc */
    public static Component value(int value) {
        return Component.text(value, NamedTextColor.WHITE);
    }

    /** @return un texte en blanc, par exemple le nom d'un vendeur */
    public static Component value(String value) {
        return Component.text(value, NamedTextColor.WHITE);
    }

    /** @return un champ de saisie sur toute la largeur, son libellé en blanc */
    public static TextDialogInput.Builder field(String key, String label) {
        return DialogInput.text(key, Component.text(label, NamedTextColor.WHITE)).width(WIDTH);
    }
}
