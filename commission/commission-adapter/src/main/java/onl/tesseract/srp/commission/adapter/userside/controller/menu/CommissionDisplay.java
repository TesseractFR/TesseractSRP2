package onl.tesseract.srp.commission.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.commission.adapter.userside.controller.message.CommissionLabels;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.GuildCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.SpawnCommissionBoard;
import onl.tesseract.srp.commission.domain.model.commission.Commission;
import onl.tesseract.srp.commission.domain.model.commission.CommissionType;
import onl.tesseract.srp.commission.domain.model.commission.CommissionDelivery;
import onl.tesseract.srp.common.adapter.userside.display.QualityDisplay;

import java.util.List;

/** Textes et lignes de lore des menus de commissions. */
public final class CommissionDisplay {
    private static final int PROGRESS_BAR_CELLS = 14;

    private CommissionDisplay() {
    }

    /** @return la première ligne du lore d'une commission : son type et le tier de son item */
    public static Component describeCommissionHeader(CommissionType commissionType, int commissionTier) {
        return coloredText(CommissionLabels.formatCommissionType(commissionType) + " · Tier " + commissionTier, NamedTextColor.DARK_GRAY);
    }

    /** @return la première ligne du lore d'une commission dont l'item a quitté le catalogue : son type seul */
    public static Component describeCommissionHeader(CommissionType commissionType) {
        return coloredText(CommissionLabels.formatCommissionType(commissionType), NamedTextColor.DARK_GRAY);
    }

    /**
     * @param totalGuildXp XP que la commission donne à la guilde une fois terminée, affichée aux membres seulement
     * @return le lore d'une commission sous son en-tête, avec ce que la livraison du joueur rapporterait
     */
    public static List<Component> describeCommission(Commission commission, int totalGuildXp, CommissionDelivery delivery,
                                                     boolean showsDeliveryHint) {
        QualityDisplay minimalQuality = QualityDisplay.from(commission.item().quality());
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .newline()
                .append(buildProgressBar(commission))
                .newline()
                .addField("Qualité minimale", minimalQuality.label(), minimalQuality.color())
                .addField("Récompense totale", commission.reward().value() + " lys", NamedTextColor.GREEN);
        if (delivery.isGuildMember() && totalGuildXp > 0) {
            lore.addField("XP de guilde totale", "+" + totalGuildXp, NamedTextColor.AQUA);
        }
        lore.newline();
        if (delivery.isEmpty()) {
            return lore.append("Tu n'as aucun item à livrer", NamedTextColor.RED).get();
        }
        lore.append("Ta livraison", NamedTextColor.GOLD)
                .newline()
                .addField("Items", String.valueOf(delivery.itemCount().value()), NamedTextColor.WHITE);
        if (delivery.hasGuildTax()) {
            lore.addField("Valeur", delivery.getItemsValue().value() + " lys", NamedTextColor.WHITE)
                    .addField("Taxe de la guilde", "-" + delivery.guildTax().value() + " lys", NamedTextColor.RED);
        }
        lore.addField("Gain total", delivery.playerEarnings().value() + " lys", NamedTextColor.GREEN);
        if (delivery.isGuildMember() && delivery.guildXp() > 0) {
            lore.addField("XP de guilde", "+" + delivery.guildXp(), NamedTextColor.AQUA);
        }
        if (showsDeliveryHint) {
            lore.newline().action("Clique pour livrer");
        }
        return lore.get();
    }

    /**
     * @param spawnRewardRate part de la valeur des items payée au spawn, affichée sur le tableau du spawn
     * @return le lore du bouton d'information du tableau
     */
    public static List<Component> describeBoard(CommissionBoard commissionBoard, double spawnRewardRate) {
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .append("Fonctionnement", NamedTextColor.GOLD).newline()
                .bullet("Les commissions sont communes")
                .bullet("Chacun livre ce qu'il peut")
                .newline()
                .append("Paiement", NamedTextColor.GOLD).newline()
                .bullet("Tu touches la part de ce que tu livres")
                .bullet("Prix fixé par la qualité minimale")
                .bullet("Une meilleure qualité ne paie pas plus");
        if (commissionBoard instanceof SpawnCommissionBoard) {
            lore.bullet("Au spawn, les montants valent " + CommissionLabels.formatPercent(spawnRewardRate) + " de la valeur des items");
        }
        lore.newline();
        if (commissionBoard instanceof GuildCommissionBoard guildBoard) {
            lore.append("Public et guilde", NamedTextColor.GOLD).newline()
                    .bullet("Public : ouvert à tous")
                    .bullet("Guilde : réservé aux membres")
                    .addField("Taxe des externes", CommissionLabels.formatUsageTax(guildBoard.getUsageTaxRate()), NamedTextColor.WHITE)
                    .newline();
        }
        return lore.append("Nouvelles commissions", NamedTextColor.GOLD).newline()
                .bullet("Une commission terminée est remplacée aussitôt")
                .bullet("Sinon, elle reste jusqu'à ce qu'elle soit terminée")
                .get();
    }

    /** @return une description d'une seule couleur, coupée à la largeur du lore */
    public static List<Component> describe(String text, NamedTextColor color) {
        return new ItemLoreBuilder().append(text, color).get();
    }

    public static Component coloredText(String content, TextColor textColor) {
        return Component.text(content, textColor).decoration(TextDecoration.ITALIC, false);
    }

    private static Component buildProgressBar(Commission commission) {
        int filledCells = PROGRESS_BAR_CELLS * commission.deliveredQuantity().value() / commission.quantity().value();
        return coloredText("■".repeat(filledCells), NamedTextColor.GREEN)
                .append(Component.text("■".repeat(PROGRESS_BAR_CELLS - filledCells), NamedTextColor.DARK_GRAY))
                .append(Component.text("  " + commission.deliveredQuantity().value() + " / " + commission.quantity().value(), NamedTextColor.YELLOW));
    }
}
