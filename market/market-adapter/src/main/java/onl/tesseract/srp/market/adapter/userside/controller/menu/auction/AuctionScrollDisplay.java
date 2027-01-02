package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import onl.tesseract.srp.contract.adapter.userside.display.ContractScrollDisplay;
import onl.tesseract.srp.contract.domain.model.contract.Contract;

import java.util.List;
import java.util.Locale;

/** Textes d'un parchemin de contrat dans les menus de l'hôtel des ventes, repris de ceux du module contrat. */
final class AuctionScrollDisplay {
    /** Les menus du marché ne sont pas encore traduits, ils sont en français. */
    private static final Locale LOCALE = Locale.FRENCH;
    private static final String QUOTE_BAR = "┃ ";

    private AuctionScrollDisplay() {
    }

    /** @return le nom du parchemin en texte simple, par exemple « Contrat · Wheat » */
    static String getName(Contract contract) {
        return PlainTextComponentSerializer.plainText().serialize(ContractScrollDisplay.createName(contract, LOCALE));
    }

    /**
     * @return la description du contrat, citée en italique derrière une barre pour que les lignes de la vente (prix,
     * vendeur, action) ressortent en dessous
     */
    static List<Component> createDescription(Contract contract) {
        return ContractScrollDisplay.createLore(contract, LOCALE).get().stream()
                .map(line -> (Component) Component.text(QUOTE_BAR, NamedTextColor.DARK_GRAY).append(line.decoration(TextDecoration.ITALIC, true)))
                .toList();
    }
}
