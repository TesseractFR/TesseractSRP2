package onl.tesseract.srp.contract.adapter.userside.controller.message;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.lib.translation.LanguageManager;

import java.util.Locale;

/**
 * Préfixes de chat des messages de contrat : neutre, erreur et succès. Le nom du module est traduit ;
 * les crochets et les couleurs restent ici. La couleur du préfixe s'applique au message qui le suit.
 */
public final class ContractChatFormats {

    private ContractChatFormats() {
    }

    public static Component contractChatFormat(Locale locale) {
        return Component.empty().color(NamedTextColor.GRAY)
                .append(Component.empty()
                        .append(Component.text("[", NamedTextColor.DARK_PURPLE, TextDecoration.BOLD))
                        .append(LanguageManager.get("srp.contract.chat.prefix", locale)
                                .colorIfAbsent(NamedTextColor.LIGHT_PURPLE))
                        .append(Component.text("] ", NamedTextColor.DARK_PURPLE, TextDecoration.BOLD)));
    }

    public static Component contractChatError(Locale locale) {
        return contractChatFormat(locale).color(NamedTextColor.RED);
    }

    public static Component contractChatSuccess(Locale locale) {
        return contractChatFormat(locale).color(NamedTextColor.GREEN);
    }
}
