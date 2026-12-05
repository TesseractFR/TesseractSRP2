package onl.tesseract.srp.contract.adapter.userside.display;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.display.QualityDisplay;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import onl.tesseract.srp.contract.domain.model.contract.ContractType;
import org.apache.commons.lang3.StringUtils;

import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.BULLET;
import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.EXPIRATION_DATE_FORMAT;

/**
 * Nom et description d'un parchemin de contrat, les mêmes partout où il s'affiche : sur l'item, et dans les menus des
 * autres modules comme l'hôtel des ventes. Chacun ajoute ensuite ce qui lui est propre, comme le PNJ à qui livrer.
 */
public final class ContractScrollDisplay {

    private ContractScrollDisplay() {
    }

    /** @return par exemple « Contrat · Wheat », en or */
    public static Component createName(Contract contract) {
        return Component.text(createTitle(contract), NamedTextColor.GOLD);
    }

    /** @return le nom du parchemin en texte simple, pour une recherche ou un tri */
    public static String createTitle(Contract contract) {
        return "Contrat · " + StringUtils.capitalize(contract.material().value());
    }

    /** @return la description du contrat, du type à l'expiration, à compléter ou à terminer par {@code get()} */
    public static ItemLoreBuilder createLore(Contract contract) {
        boolean isCraft = contract.type() == ContractType.CRAFT;
        QualityDisplay minimalQuality = QualityDisplay.from(contract.minimalQuality());
        return new ItemLoreBuilder()
                .append((isCraft ? "Artisanat" : "Récolte") + " · " + StringUtils.capitalize(contract.client().name()), NamedTextColor.DARK_GRAY)
                .newline(2)
                .append("À livrer", NamedTextColor.GOLD)
                .newline()
                .append(BULLET + "Quantité : " + contract.quantity(), NamedTextColor.WHITE)
                .newline()
                .append(BULLET + "Qualité minimale : ", NamedTextColor.WHITE)
                .append(minimalQuality.label(), minimalQuality.color())
                .newline(2)
                .append("Récompense", NamedTextColor.GOLD)
                .newline()
                .append(BULLET + "Gain : " + contract.reward().value() + " lys", NamedTextColor.GREEN)
                .newline(2)
                .append("Expire le : " + EXPIRATION_DATE_FORMAT.format(contract.expiresAt()), NamedTextColor.RED);
    }
}
