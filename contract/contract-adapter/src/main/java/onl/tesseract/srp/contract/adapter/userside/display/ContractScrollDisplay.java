package onl.tesseract.srp.contract.adapter.userside.display;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.translation.LanguageManager;
import onl.tesseract.srp.common.adapter.userside.display.QualityDisplay;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import org.apache.commons.lang3.StringUtils;

import java.util.Locale;
import java.util.Map;

import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.BULLET;
import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.EXPIRATION_DATE_FORMAT;
import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.SCROLL_KEY;

/**
 * Nom et description d'un parchemin de contrat, les mêmes partout où il s'affiche : sur l'item, et dans les menus des
 * autres modules comme l'hôtel des ventes. Chacun ajoute ensuite ce qui lui est propre, comme le PNJ à qui livrer.
 */
public final class ContractScrollDisplay {

    private ContractScrollDisplay() {
    }

    /** @return par exemple « Contrat · Wheat », en or, dans la langue donnée */
    public static Component createName(Contract contract, Locale locale) {
        return LanguageManager.get(SCROLL_KEY + "name", Map.of("material", StringUtils.capitalize(contract.material().value())), locale)
                .color(NamedTextColor.GOLD);
    }

    /** @return la description du contrat, du type à l'expiration, dans la langue donnée, à compléter ou à terminer par {@code get()} */
    public static ItemLoreBuilder createLore(Contract contract, Locale locale) {
        QualityDisplay minimalQuality = QualityDisplay.from(contract.minimalQuality());
        return new ItemLoreBuilder()
                .append(LanguageManager.get(SCROLL_KEY + "type." + contract.type().name(), locale)
                        .color(NamedTextColor.DARK_GRAY))
                .append(" · " + StringUtils.capitalize(contract.client().name()), NamedTextColor.DARK_GRAY)
                .newline(2)
                .append(LanguageManager.get(SCROLL_KEY + "to_deliver", locale).color(NamedTextColor.GOLD))
                .newline()
                .append(BULLET, NamedTextColor.WHITE)
                .append(LanguageManager.get(SCROLL_KEY + "quantity", Map.of("quantity", contract.quantity()), locale)
                        .color(NamedTextColor.WHITE))
                .newline()
                .append(BULLET, NamedTextColor.WHITE)
                .append(LanguageManager.get(SCROLL_KEY + "minimal_quality", locale).color(NamedTextColor.WHITE))
                .append(" ", NamedTextColor.WHITE)
                .append(LanguageManager.get("quality." + contract.minimalQuality().name(), locale)
                        .color(minimalQuality.color()))
                .newline(2)
                .append(LanguageManager.get(SCROLL_KEY + "reward", locale).color(NamedTextColor.GOLD))
                .newline()
                .append(BULLET, NamedTextColor.GREEN)
                .append(LanguageManager.get(SCROLL_KEY + "gain", Map.of("reward", contract.reward().value()), locale)
                        .color(NamedTextColor.GREEN))
                .newline(2)
                .append(LanguageManager.get(SCROLL_KEY + "expires_at",
                                Map.of("date", EXPIRATION_DATE_FORMAT.format(contract.expiresAt())), locale)
                        .color(NamedTextColor.RED));
    }
}
