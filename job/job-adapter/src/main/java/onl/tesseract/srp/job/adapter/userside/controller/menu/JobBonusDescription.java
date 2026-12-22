package onl.tesseract.srp.job.adapter.userside.controller.menu;

import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.TalentBonusValue;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Libellés des bonus de talent affichés au joueur dans les menus.
 * <p>
 * Cette classe vit dans l'adapter parce que le domaine ne formate jamais de message pour le joueur.
 */
public final class JobBonusDescription {

    private JobBonusDescription() {
    }

    /**
     * Donne le nom court d'un bonus, utilisé dans le nom des talents.
     *
     * @param bonus le bonus
     * @return le nom affiché au joueur
     */
    public static String nameOf(Bonus bonus) {
        return switch (bonus) {
            case QUALITY -> "Qualité";
            case LOOT_CHANCE -> "Chance de butin";
            case MONEY -> "Argent";
            case XP -> "XP";
        };
    }

    public static NamedTextColor colorOf(Bonus bonus) {
        return switch (bonus) {
            case QUALITY -> NamedTextColor.AQUA;
            case LOOT_CHANCE -> NamedTextColor.GREEN;
            case MONEY -> NamedTextColor.GOLD;
            case XP -> NamedTextColor.YELLOW;
        };
    }

    /**
     * Donne la valeur d'un bonus en pourcentage, par exemple « +2,5 % ».
     *
     * @param bonusValue la valeur du bonus
     * @return le pourcentage affiché au joueur
     */
    public static String percentageOf(TalentBonusValue bonusValue) {
        return "+" + formatPercentage(bonusValue);
    }

    /** La chance de butin est une chance complète, sans « + » : les autres bonus s'ajoutent à une valeur de base. */
    public static String totalOf(Bonus bonus, TalentBonusValue bonusValue) {
        return bonus == Bonus.LOOT_CHANCE ? formatPercentage(bonusValue) : percentageOf(bonusValue);
    }

    private static String formatPercentage(TalentBonusValue bonusValue) {
        return new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.FRENCH))
                .format(bonusValue.value() * 100) + " %";
    }

    /**
     * Donne le libellé d'un bonus.
     *
     * @param bonus le bonus
     * @return le texte affiché au joueur
     */
    public static String of(Bonus bonus) {
        return switch (bonus) {
            case QUALITY -> "Tu obtiens cet item en meilleure qualité.";
            case LOOT_CHANCE -> "Tu obtiens cet item plus souvent.";
            case MONEY -> "Cet item rapporte plus d'argent en contrat.";
            case XP -> "Cet item rapporte plus d'XP de métier.";
        };
    }
}
