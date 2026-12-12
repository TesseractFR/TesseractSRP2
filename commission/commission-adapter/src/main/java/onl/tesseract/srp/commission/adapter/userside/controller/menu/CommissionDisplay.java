package onl.tesseract.srp.commission.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.commission.adapter.userside.controller.message.CommissionLabels;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardUpgradeType;
import onl.tesseract.srp.commission.domain.model.board.GuildCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.SpawnCommissionBoard;
import onl.tesseract.srp.commission.domain.model.commission.Commission;
import onl.tesseract.srp.commission.domain.model.commission.CommissionType;
import onl.tesseract.srp.commission.domain.model.commission.CommissionDelivery;
import onl.tesseract.srp.common.adapter.userside.display.QualityDisplay;

import java.util.List;

import static net.kyori.adventure.text.Component.text;

/** Textes et lignes de lore des menus de commissions. */
public final class CommissionDisplay {
    private static final int PROGRESS_BAR_CELLS = 14;

    private CommissionDisplay() {
    }

    /** @return la première ligne du lore d'une commission : son type et le tier de son item */
    public static Component describeCommissionHeader(CommissionType commissionType, int commissionTier) {
        return text(CommissionLabels.formatCommissionType(commissionType) + " · Tier " + commissionTier, NamedTextColor.DARK_GRAY);
    }

    /** @return la première ligne du lore d'une commission dont l'item a quitté le catalogue : son type seul */
    public static Component describeCommissionHeader(CommissionType commissionType) {
        return text(CommissionLabels.formatCommissionType(commissionType), NamedTextColor.DARK_GRAY);
    }

    /**
     * @param header       première ligne du lore, construite par {@link #describeCommissionHeader}
     * @param totalGuildXp XP que la commission donne à la guilde une fois terminée, affichée aux membres seulement
     * @return le lore d'une commission, avec ce que la livraison du joueur rapporterait
     */
    public static List<Component> describeCommission(Component header, Commission commission, int totalGuildXp,
                                                     CommissionDelivery delivery, boolean showsDeliveryHint) {
        QualityDisplay minimalQuality = QualityDisplay.from(commission.item().quality());
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .append(header)
                .newline()
                .newline()
                .append(buildProgressBar(commission))
                .newline()
                .addField(text("Qualité minimale"), text(minimalQuality.label(), minimalQuality.color()))
                .addField(text("Récompense totale"), text(commission.reward().value() + " lys", NamedTextColor.GREEN));
        if (delivery.isGuildMember() && totalGuildXp > 0) {
            lore.addField(text("XP de guilde totale"), text("+" + totalGuildXp, NamedTextColor.AQUA));
        }
        lore.newline();
        if (delivery.isEmpty()) {
            return lore.append(text("Tu n'as aucun item à livrer", NamedTextColor.RED)).get();
        }
        lore.append(text("Ta livraison", NamedTextColor.GOLD))
                .newline()
                .addField(text("Items"), text(delivery.itemCount().value(), NamedTextColor.WHITE));
        if (delivery.hasGuildTax()) {
            lore.addField(text("Valeur"), text(delivery.getItemsValue().value() + " lys", NamedTextColor.WHITE))
                    .addField(text("Taxe de la guilde"), text("-" + delivery.guildTax().value() + " lys", NamedTextColor.RED));
        }
        lore.addField(text("Gain total"), text(delivery.playerEarnings().value() + " lys", NamedTextColor.GREEN));
        if (delivery.isGuildMember() && delivery.guildXp() > 0) {
            lore.addField(text("XP de guilde"), text("+" + delivery.guildXp(), NamedTextColor.AQUA));
        }
        if (showsDeliveryHint) {
            lore.newline().action().append(text("Clique pour livrer", NamedTextColor.YELLOW)).newline();
        }
        return lore.get();
    }

    /**
     * @param spawnRewardRate part de la valeur des items payée au spawn, affichée sur le tableau du spawn
     * @return le lore du bouton d'information du tableau
     */
    public static List<Component> describeBoard(CommissionBoard commissionBoard, double spawnRewardRate) {
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .append(text("Fonctionnement", NamedTextColor.GOLD)).newline()
                .bullet().append(text("Les commissions sont communes", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Chacun livre ce qu'il peut", NamedTextColor.GRAY)).newline()
                .newline()
                .append(text("Paiement", NamedTextColor.GOLD)).newline()
                .bullet().append(text("Tu touches la part de ce que tu livres", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Prix fixé par la qualité minimale", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Une meilleure qualité ne paie pas plus", NamedTextColor.GRAY)).newline();
        if (commissionBoard instanceof SpawnCommissionBoard) {
            lore.bullet().append(text("Au spawn, les montants valent " + CommissionLabels.formatPercent(spawnRewardRate)
                    + " de la valeur des items", NamedTextColor.GRAY)).newline();
        }
        lore.newline();
        if (commissionBoard instanceof GuildCommissionBoard guildBoard) {
            lore.append(text("Public et guilde", NamedTextColor.GOLD)).newline()
                    .bullet().append(text("Public : ouvert à tous", NamedTextColor.GRAY)).newline()
                    .bullet().append(text("Guilde : réservé aux membres", NamedTextColor.GRAY)).newline()
                    .addField(text("Taxe des externes"),
                            text(CommissionLabels.formatUsageTax(guildBoard.getUsageTaxRate()), NamedTextColor.WHITE))
                    .newline();
        }
        return lore.append(text("Nouvelles commissions", NamedTextColor.GOLD)).newline()
                .bullet().append(text("Une commission terminée est remplacée aussitôt", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Sinon, elle reste jusqu'à ce qu'elle soit terminée", NamedTextColor.GRAY)).newline()
                .get();
    }

    /** @return ce qu'apporte l'amélioration, en une phrase */
    public static String describeUpgrade(CommissionBoardUpgradeType upgradeType) {
        return switch (upgradeType) {
            case BOARD_TIER -> "Débloque les paliers suivants des autres améliorations";
            case MAX_HARVEST_TIER -> "Débloque des matériaux de récolte plus avancés pour plus de gains";
            case MAX_CRAFT_TIER -> "Débloque des recettes plus avancées pour plus de gains";
            case HARVEST_SLOTS -> "Ajoute une commission de récolte en public et en guilde";
            case CRAFT_SLOTS -> "Ajoute une commission d'artisanat en public et en guilde";
            case MONEY_BONUS -> "Augmente les gains des commissions";
        };
    }

    /** @param moneyBonusRate taux du bonus d'argent à ce niveau, utilisé seulement pour le bonus d'argent */
    public static String formatUpgradeLevel(CommissionBoardUpgradeType upgradeType, int upgradeLevel, double moneyBonusRate) {
        return switch (upgradeType) {
            case BOARD_TIER, MAX_HARVEST_TIER, MAX_CRAFT_TIER -> "Tier " + upgradeLevel;
            case HARVEST_SLOTS, CRAFT_SLOTS -> upgradeLevel + " en public et en guilde";
            case MONEY_BONUS -> "+" + CommissionLabels.formatPercent(moneyBonusRate);
        };
    }

    private static Component buildProgressBar(Commission commission) {
        int filledCells = PROGRESS_BAR_CELLS * commission.deliveredQuantity().value() / commission.quantity().value();
        return text("■".repeat(filledCells), NamedTextColor.GREEN)
                .append(text("■".repeat(PROGRESS_BAR_CELLS - filledCells), NamedTextColor.DARK_GRAY))
                .append(text("  " + commission.deliveredQuantity().value() + " / " + commission.quantity().value(), NamedTextColor.YELLOW));
    }
}
