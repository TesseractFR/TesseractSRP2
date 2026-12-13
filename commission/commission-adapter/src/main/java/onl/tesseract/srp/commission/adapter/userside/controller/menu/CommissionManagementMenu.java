package onl.tesseract.srp.commission.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.srp.commission.adapter.userside.controller.message.CommissionLabels;
import onl.tesseract.srp.commission.adapter.userside.controller.message.CommissionMessageFormatter;
import onl.tesseract.srp.commission.domain.model.board.GuildCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardDeliveryProgress;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardDeliveryRequirement;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardUpgradeConditions;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardUpgradeType;
import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import onl.tesseract.srp.commission.domain.model.commission.CommissionType;
import onl.tesseract.srp.commission.domain.model.exception.CommissionException;
import onl.tesseract.srp.commission.domain.port.userside.CommissionBoardTaxService;
import onl.tesseract.srp.commission.domain.port.userside.CommissionBoardUpgradeService;
import onl.tesseract.srp.commission.domain.port.userside.CommissionBoardService;
import onl.tesseract.srp.common.adapter.userside.display.QualityDisplay;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButton;
import onl.tesseract.srp.common.adapter.userside.menu.ItemAdderMenu;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

import static net.kyori.adventure.text.Component.text;

/** Menu de gestion d'un tableau de guilde : améliorations payées par la banque et taxe des externes. */
public class CommissionManagementMenu extends ItemAdderMenu {
    private static final String BACKGROUND_ID = "tesseract:commission_board_upgrade_menu";
    private static final int TEXTURE_OFFSET = -8;

    private static final int BOARD_TIER_SLOT = 30;
    private static final int MAX_HARVEST_TIER_SLOT = 9;
    private static final int HARVEST_SLOTS_SLOT = 11;
    private static final int MONEY_BONUS_SLOT = 13;
    private static final int CRAFT_SLOTS_SLOT = 15;
    private static final int MAX_CRAFT_TIER_SLOT = 17;
    private static final int USAGE_TAX_SLOT = 32;
    private static final int BACK_SLOT = 36;
    private static final int INFORMATION_SLOT = 44;
    private static final int USAGE_TAX_STEP_PERCENT = 5;

    private final GuildCommissionBoard commissionBoard;
    private final CommissionBoardMenu commissionBoardMenu;
    private final CommissionBoardService commissionBoardService;
    private final CommissionBoardUpgradeService commissionBoardUpgradeService;
    private final CommissionBoardTaxService commissionBoardTaxService;
    private final CommissionMessageFormatter commissionMessageFormatter;

    public CommissionManagementMenu(GuildCommissionBoard commissionBoard, CommissionBoardMenu commissionBoardMenu,
                                    CommissionBoardService commissionBoardService,
                                    CommissionBoardUpgradeService commissionBoardUpgradeService,
                                    CommissionBoardTaxService commissionBoardTaxService,
                                    CommissionMessageFormatter commissionMessageFormatter) {
        super(MenuSize.Five, BACKGROUND_ID, "", null, TEXTURE_OFFSET);
        this.commissionBoard = commissionBoard;
        this.commissionBoardMenu = commissionBoardMenu;
        this.commissionBoardService = commissionBoardService;
        this.commissionBoardUpgradeService = commissionBoardUpgradeService;
        this.commissionBoardTaxService = commissionBoardTaxService;
        this.commissionMessageFormatter = commissionMessageFormatter;
    }

    @Override
    public void placeButtons(Player viewer) {
        addUpgradeButton(viewer, BOARD_TIER_SLOT, CommissionBoardUpgradeType.BOARD_TIER, Material.NETHER_STAR);
        addUpgradeButton(viewer, MAX_HARVEST_TIER_SLOT, CommissionBoardUpgradeType.MAX_HARVEST_TIER, Material.IRON_PICKAXE);
        addUpgradeButton(viewer, HARVEST_SLOTS_SLOT, CommissionBoardUpgradeType.HARVEST_SLOTS, Material.CHEST);
        addUpgradeButton(viewer, MONEY_BONUS_SLOT, CommissionBoardUpgradeType.MONEY_BONUS, Material.GOLD_INGOT);
        addUpgradeButton(viewer, CRAFT_SLOTS_SLOT, CommissionBoardUpgradeType.CRAFT_SLOTS, Material.BARREL);
        addUpgradeButton(viewer, MAX_CRAFT_TIER_SLOT, CommissionBoardUpgradeType.MAX_CRAFT_TIER, Material.ANVIL);
        addUsageTaxButton(viewer);
        addButton(BACK_SLOT, getCustomButtonItemStack(CustomMenuButton.MENU_BACK_ARROW_BUTTON),
                () -> commissionBoardMenu.reopenWithUpToDateBoard(viewer));
        addInformationButton();
    }

    private void addUpgradeButton(Player viewer, int buttonSlot, CommissionBoardUpgradeType upgradeType, Material iconMaterial) {
        int currentLevel = commissionBoard.getLevels().getLevel(upgradeType);
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .append(text(CommissionDisplay.describeUpgrade(upgradeType), NamedTextColor.GRAY))
                .newline(2)
                .addField(text("Actuel"), text(formatLevel(upgradeType, currentLevel), NamedTextColor.WHITE));
        commissionBoardUpgradeService.findNextUpgradeConditions(commissionBoard, upgradeType).ifPresentOrElse(conditions -> {
            lore.addField(text("Prochain"), text(formatLevel(upgradeType, currentLevel + 1), NamedTextColor.GREEN)).newline();
            describeConditions(lore, conditions);
        }, () -> lore.newline().append(text("Niveau maximal atteint", NamedTextColor.GREEN)));
        ItemStack upgradeIcon = new ItemBuilder(iconMaterial).name(CommissionLabels.formatUpgradeName(upgradeType), NamedTextColor.GOLD)
                .lore(lore.get()).build();
        addButton(buttonSlot, upgradeIcon, () -> {
            upgradeBoard(viewer, upgradeType);
            reopenWithUpToDateBoard(viewer);
        });
    }

    private void upgradeBoard(Player viewer, CommissionBoardUpgradeType upgradeType) {
        try {
            commissionBoardUpgradeService.upgradeBoard(new PlayerId(viewer.getUniqueId()), commissionBoard.getId(), upgradeType);
            viewer.sendMessage(commissionMessageFormatter.formatUpgradeSucceeded(upgradeType));
        } catch (CommissionException refusal) {
            viewer.sendMessage(commissionMessageFormatter.formatRefusal(refusal));
        }
    }

    private String formatLevel(CommissionBoardUpgradeType upgradeType, int upgradeLevel) {
        double moneyBonusRate = commissionBoardUpgradeService.getMoneyBonusRate(upgradeLevel);
        return CommissionDisplay.formatUpgradeLevel(upgradeType, upgradeLevel, moneyBonusRate);
    }

    /** Affiche chaque condition évaluée par le domaine, en vert si elle est remplie et en rouge sinon. */
    private static void describeConditions(ItemLoreBuilder lore, CommissionBoardUpgradeConditions conditions) {
        lore.append(text("Conditions", NamedTextColor.GOLD)).newline()
                .addField(text("Coût"), text(conditions.step().cost().value() + " lys", toConditionColor(conditions.hasEnoughMoney())));
        if (conditions.step().requiredBoardTier() > 1) {
            lore.addField(text("Tier du tableau"),
                    text(conditions.step().requiredBoardTier(), toConditionColor(conditions.hasBoardTier())));
        }
        conditions.deliveryProgress().forEach(progress -> describeDeliveryProgress(lore, progress));
        lore.newline();
        if (conditions.areAllMet()) {
            lore.action().append(text("Clique pour améliorer", NamedTextColor.YELLOW)).newline();
        } else {
            lore.append(text("Conditions non remplies", NamedTextColor.RED));
        }
    }

    private static void describeDeliveryProgress(ItemLoreBuilder lore, CommissionBoardDeliveryProgress progress) {
        CommissionBoardDeliveryRequirement requirement = progress.requirement();
        String itemKind = requirement.type() == CommissionType.HARVEST ? "Items de récolte livrés" : "Items d'artisanat livrés";
        String count = progress.deliveredItemCount().min(requirement.itemCount()).value() + " / " + requirement.itemCount().value();
        QualityDisplay minimalQuality = QualityDisplay.from(requirement.minimalQuality());
        lore.addField(text(itemKind), text(count, toConditionColor(progress.isMet())))
                .append(text("sur des commissions de qualité ", NamedTextColor.DARK_GRAY))
                .append(text(minimalQuality.label(), minimalQuality.color()))
                .append(text(" ou plus", NamedTextColor.DARK_GRAY))
                .newline();
    }

    private static NamedTextColor toConditionColor(boolean isMet) {
        return isMet ? NamedTextColor.GREEN : NamedTextColor.RED;
    }

    private void addUsageTaxButton(Player viewer) {
        String stepLabel = USAGE_TAX_STEP_PERCENT + " %";
        List<Component> lore = new ItemLoreBuilder()
                .append(text("Payée par les joueurs hors de la guilde et versée à la banque", NamedTextColor.GRAY))
                .newline(2)
                .addField(text("Actuelle"), text(CommissionLabels.formatUsageTax(commissionBoard.getUsageTaxRate()), NamedTextColor.WHITE))
                .addField(text("Maximum"), text(UsageTaxRate.MAX_PERCENT + " %", NamedTextColor.WHITE))
                .newline()
                .action().append(text("Clic gauche : +" + stepLabel, NamedTextColor.YELLOW)).newline()
                .action().append(text("Clic droit : -" + stepLabel, NamedTextColor.YELLOW)).newline()
                .get();
        ItemStack usageTaxIcon = new ItemBuilder(Material.EMERALD).name("Taxe des externes", NamedTextColor.GOLD).lore(lore).build();
        addButton(USAGE_TAX_SLOT, usageTaxIcon, event -> {
            int taxChange = event.isLeftClick() ? USAGE_TAX_STEP_PERCENT : -USAGE_TAX_STEP_PERCENT;
            changeUsageTax(viewer, commissionBoard.getUsageTaxRate().percent() + taxChange);
            reopenWithUpToDateBoard(viewer);
        });
    }

    private void changeUsageTax(Player viewer, int usageTaxPercent) {
        try {
            commissionBoardTaxService.changeUsageTax(new PlayerId(viewer.getUniqueId()), commissionBoard.getId(), usageTaxPercent);
            viewer.sendMessage(commissionMessageFormatter.formatUsageTaxChanged(new UsageTaxRate(usageTaxPercent)));
        } catch (CommissionException refusal) {
            viewer.sendMessage(commissionMessageFormatter.formatRefusal(refusal));
        }
    }

    private void addInformationButton() {
        int boardTier = commissionBoard.getLevels().boardTier();
        MoneyValue bankBalance = commissionBoardUpgradeService.getBankBalance(commissionBoard.getGuildId());
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .addField(text("Banque de la guilde"), text(bankBalance.value() + " lys", NamedTextColor.GREEN))
                .addField(text("Tier du tableau"), text(boardTier, NamedTextColor.WHITE))
                .newline()
                .append(text("Fonctionnement", NamedTextColor.GOLD)).newline()
                .bullet().append(text("Le tier du tableau fixe jusqu'où vont les autres améliorations", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Il monte quand assez d'items ont été livrés sur ce tableau, à la qualité demandée",
                        NamedTextColor.GRAY)).newline()
                .bullet().append(text("Tout est payé par la banque de la guilde", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Les commissions en cours ne changent pas", NamedTextColor.GRAY)).newline()
                .newline()
                .append(text("Maximum au tier " + boardTier, NamedTextColor.GOLD)).newline();
        for (CommissionBoardUpgradeType upgradeType : CommissionBoardUpgradeType.values()) {
            if (upgradeType != CommissionBoardUpgradeType.BOARD_TIER) {
                int maxLevel = commissionBoardUpgradeService.getMaxLevelAtBoardTier(commissionBoard, upgradeType);
                lore.addField(text(CommissionLabels.formatUpgradeName(upgradeType)),
                        text(formatLevel(upgradeType, maxLevel), NamedTextColor.WHITE));
            }
        }
        addButton(INFORMATION_SLOT, new ItemBuilder(getCustomButtonItemStack(CustomMenuButton.MENU_INFORMATION_BUTTON))
                .name("Informations", NamedTextColor.GOLD)
                .lore(lore.get())
                .build());
    }

    private void reopenWithUpToDateBoard(Player viewer) {
        new CommissionManagementMenu(commissionBoardService.openGuildBoard(commissionBoard.getGuildId()), commissionBoardMenu, commissionBoardService,
                commissionBoardUpgradeService, commissionBoardTaxService, commissionMessageFormatter).open(viewer);
    }
}
