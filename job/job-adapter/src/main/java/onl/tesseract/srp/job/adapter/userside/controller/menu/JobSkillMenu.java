package onl.tesseract.srp.job.adapter.userside.controller.menu;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButton;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButtonItems;
import onl.tesseract.srp.common.adapter.userside.menu.ItemAdderBiMenu;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.exception.JobException;
import onl.tesseract.srp.job.domain.model.exception.NotEnoughTalentPointsException;
import onl.tesseract.srp.job.domain.model.exception.TalentMaxLevelReachedException;
import onl.tesseract.srp.job.domain.model.exception.TalentNotAccessibleException;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentLevel;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talenttree.Arrow;
import onl.tesseract.srp.job.domain.model.talenttree.CellPosition;
import onl.tesseract.srp.job.domain.model.talenttree.CellType;
import onl.tesseract.srp.job.domain.model.talenttree.Direction;
import onl.tesseract.srp.job.domain.model.talenttree.RootCell;
import onl.tesseract.srp.job.domain.model.talenttree.SkillCell;
import onl.tesseract.srp.job.domain.model.talenttree.TalentTree;
import onl.tesseract.srp.job.domain.port.userside.JobExperienceService;
import onl.tesseract.srp.job.domain.port.userside.JobPlayerProgressionService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentBonusService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentTreeService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static net.kyori.adventure.text.Component.text;

/**
 * Menu de l'arbre de talents d'un métier.
 * <p>
 * L'inventaire du haut affiche une fenêtre de six rangées sur neuf colonnes de l'arbre, centrée sur
 * la racine à l'ouverture, sur le fond ItemsAdder {@value #BACKGROUND_ID}. L'inventaire du joueur sert de
 * barre de navigation : une croix de défilement dans les quatre directions autour d'un résumé de la progression,
 * un bouton pour revenir au menu précédent et un bouton pour fermer. La rangée du bas liste les items du métier :
 * un clic sur l'un d'eux centre l'arbre sur son talent de déblocage.
 */
public class JobSkillMenu extends ItemAdderBiMenu {
    private static final Logger LOGGER = LoggerFactory.getLogger(JobSkillMenu.class);

    private static final String BACKGROUND_ID = "tesseract:job_skill_menu";
    /** Décalage du nom du métier, réglé pour tomber dans la plaque du fond. */
    private static final int TITLE_OFFSET = 78;
    private static final TextColor TITLE_COLOR = TextColor.color(0xF0C850);

    private static final int VISIBLE_ROWS = 6;
    private static final int VISIBLE_COLUMNS = 9;
    private static final Material DEFAULT_TALENT_ICON = Material.RABBIT_FOOT;

    private static final int SCROLL_UP_INDEX = 13;
    private static final int SCROLL_LEFT_INDEX = 21;
    private static final int INFORMATION_INDEX = 22;
    private static final int SCROLL_RIGHT_INDEX = 23;
    private static final int BACK_INDEX = 27;
    private static final int SCROLL_DOWN_INDEX = 31;
    private static final int CLOSE_INDEX = 35;

    private static final int PREVIOUS_ITEMS_INDEX = 0;
    private static final int FIRST_ITEM_INDEX = 1;
    private static final int NEXT_ITEMS_INDEX = 8;
    private static final int VISIBLE_ITEMS = 7;

    private final PlayerId playerId;
    private final Job job;
    private final JobTalentTreeService jobTalentTreeService;
    private final JobPlayerProgressionService jobPlayerProgressionService;
    private final JobExperienceService jobExperienceService;
    private final CustomItemService customItemService;
    private final TalentDescription talentDescription;
    private final List<Talent> unlockTalents;

    private TalentTree talentTree;
    private Map<CellPosition, Map<Direction, List<TalentName>>> talentsByBranch;
    private int rowOffset;
    private int columnOffset;
    private int itemOffset;

    public JobSkillMenu(PlayerId playerId,
                        Job job,
                        JobTalentTreeService jobTalentTreeService,
                        JobPlayerProgressionService jobPlayerProgressionService,
                        JobExperienceService jobExperienceService,
                        JobTalentBonusService jobTalentBonusService,
                        CustomItemService customItemService,
                        Menu previous) {
        super(MenuSize.Six, BACKGROUND_ID, job.jobDisplayName().value(), TITLE_COLOR, previous, TITLE_OFFSET);
        this.playerId = playerId;
        this.job = job;
        this.jobTalentTreeService = jobTalentTreeService;
        this.jobPlayerProgressionService = jobPlayerProgressionService;
        this.jobExperienceService = jobExperienceService;
        this.customItemService = customItemService;
        this.talentDescription = new TalentDescription(playerId, job, jobPlayerProgressionService,
                jobTalentBonusService, customItemService);
        this.unlockTalents = job.talents().findUnlockTalents().stream()
                .sorted(Comparator.comparing(talentDescription::nameOf))
                .toList();
    }

    @Override
    public void placeButtons(Player viewer) {
        try {
            talentTree = jobTalentTreeService.getTalentTree(job.jobName());
            talentsByBranch = talentTree.findTalentsByBranch();
        } catch (Exception exception) {
            LOGGER.error("Failed to open skill menu for job {}", job, exception);
            viewer.sendMessage(text(
                    "Une erreur est survenue lors de l'ouverture du menu. Veuillez contacter un administrateur.",
                    NamedTextColor.RED
            ));
            close();
            return;
        }

        showWindowCenteredOnRoot();
        showItemsFrom(0);
    }

    private void showWindowCenteredOnRoot() {
        showWindowCenteredOn(talentTree.findRoot().orElse(new CellPosition(0, 0)));
    }

    private void showWindowCenteredOn(CellPosition center) {
        showWindow(center.row() - VISIBLE_ROWS / 2, center.column() - VISIBLE_COLUMNS / 2);
    }

    private void showWindow(int rowOffset, int columnOffset) {
        clearTop();
        this.rowOffset = clamp(rowOffset, maxRowOffset());
        this.columnOffset = clamp(columnOffset, maxColumnOffset());

        CellType[][] matrix = talentTree.matrix();
        int lastRow = Math.min(matrix.length, this.rowOffset + VISIBLE_ROWS);
        for (int row = this.rowOffset; row < lastRow; row++) {
            int lastColumn = Math.min(matrix[row].length, this.columnOffset + VISIBLE_COLUMNS);
            for (int column = this.columnOffset; column < lastColumn; column++) {
                int index = (column - this.columnOffset)
                        + ((VISIBLE_ROWS - 1 - (row - this.rowOffset)) * VISIBLE_COLUMNS);
                placeCell(matrix[row][column], new CellPosition(row, column), index);
            }
        }

        placeNavigation();
    }

    private static int clamp(int value, int max) {
        return Math.max(0, Math.min(value, max));
    }

    private int treeHeight() {
        return talentTree.matrix().length;
    }

    private int treeWidth() {
        CellType[][] matrix = talentTree.matrix();
        return matrix.length == 0 ? 0 : matrix[0].length;
    }

    private int maxRowOffset() {
        return Math.max(0, treeHeight() - VISIBLE_ROWS);
    }

    private int maxColumnOffset() {
        return Math.max(0, treeWidth() - VISIBLE_COLUMNS);
    }

    private void placeNavigation() {
        placeScrollButton(SCROLL_UP_INDEX, CustomMenuButton.JOB_MENU_UP_BUTTON, "Monter",
                "Voir les talents du haut", rowOffset < maxRowOffset(),
                () -> showWindow(rowOffset + 1, columnOffset));
        placeScrollButton(SCROLL_DOWN_INDEX, CustomMenuButton.JOB_MENU_DOWN_BUTTON, "Descendre",
                "Voir les talents du bas", rowOffset > 0,
                () -> showWindow(rowOffset - 1, columnOffset));
        placeScrollButton(SCROLL_LEFT_INDEX, CustomMenuButton.JOB_MENU_LEFT_BUTTON, "Aller à gauche",
                "Voir les talents de gauche", columnOffset > 0,
                () -> showWindow(rowOffset, columnOffset - 1));
        placeScrollButton(SCROLL_RIGHT_INDEX, CustomMenuButton.JOB_MENU_RIGHT_BUTTON, "Aller à droite",
                "Voir les talents de droite", columnOffset < maxColumnOffset(),
                () -> showWindow(rowOffset, columnOffset + 1));

        addBottomButton(INFORMATION_INDEX, informationItem(), event -> showWindowCenteredOnRoot());

        addBottomButton(BACK_INDEX, new ItemBuilder(getCustomButtonItemStack(CustomMenuButton.JOB_MENU_BACK_BUTTON))
                .name("Retour aux métiers", NamedTextColor.GOLD)
                .build(), event -> getPrevious().open(viewer));

        addBottomButton(CLOSE_INDEX, new ItemBuilder(getCustomButtonItemStack(CustomMenuButton.JOB_MENU_CLOSE_BUTTON))
                .name("Fermer", NamedTextColor.RED)
                .build(), event -> close());
    }

    /**
     * Place une flèche de défilement, masquée quand il n'y a plus rien à voir dans ce sens.
     */
    private void placeScrollButton(int index,
                                   CustomMenuButton button,
                                   String name,
                                   String description,
                                   boolean enabled,
                                   Runnable scroll) {
        ItemStack item = new ItemBuilder(getCustomButtonItemStack(button))
                .name(name, NamedTextColor.GOLD)
                .lore(new ItemLoreBuilder().append(text(description, NamedTextColor.GRAY)).get())
                .build()
                .asQuantity(enabled ? 1 : 0);
        addBottomButton(index, item, event -> scroll.run());
    }

    private void showItemsFrom(int itemOffset) {
        int maxItemOffset = Math.max(0, unlockTalents.size() - VISIBLE_ITEMS);
        this.itemOffset = clamp(itemOffset, maxItemOffset);
        int lastItem = Math.min(unlockTalents.size(), this.itemOffset + VISIBLE_ITEMS);
        for (int position = this.itemOffset; position < lastItem; position++) {
            placeItem(unlockTalents.get(position), FIRST_ITEM_INDEX + position - this.itemOffset);
        }
        placeScrollButton(PREVIOUS_ITEMS_INDEX, CustomMenuButton.JOB_MENU_LEFT_BUTTON, "Items précédents",
                "Voir les autres items du métier", this.itemOffset > 0,
                () -> showItemsFrom(this.itemOffset - VISIBLE_ITEMS));
        placeScrollButton(NEXT_ITEMS_INDEX, CustomMenuButton.JOB_MENU_RIGHT_BUTTON, "Items suivants",
                "Voir les autres items du métier", this.itemOffset < maxItemOffset,
                () -> showItemsFrom(this.itemOffset + VISIBLE_ITEMS));
    }

    private void placeItem(Talent unlockTalent, int index) {
        TalentLevel level = jobPlayerProgressionService.getTalentLevel(playerId, job.jobName(), unlockTalent.name());
        addBottomButton(index, new ItemBuilder(talentIcon(unlockTalent))
                .name(talentDescription.titleOf(unlockTalent, displayState(unlockTalent, level)))
                .lore(talentDescription.summarizeItem(unlockTalent))
                .enchanted(level.isUnlocked())
                .flags(ItemFlag.HIDE_ATTRIBUTES)
                .build(), event -> talentTree.findTalent(unlockTalent.name()).ifPresent(this::showWindowCenteredOn));
    }

    private ItemStack informationItem() {
        ItemLoreBuilder lore = JobProgressDescription.describe(
                        jobExperienceService.getExperienceProgress(playerId, job.jobName()),
                        jobPlayerProgressionService.getAvailableTalentPoints(playerId, job.jobName()))
                .newline()
                .append(text("Couleur des branches :", NamedTextColor.GRAY));
        for (BranchDisplayState state : BranchDisplayState.values()) {
            lore.newline().append(text("■ ", state.color())).append(text(state.label(), NamedTextColor.GRAY));
        }
        lore.newline(2).action().append(text(" Clique pour recentrer l'arbre", NamedTextColor.YELLOW));

        return new ItemBuilder(getCustomButtonItemStack(CustomMenuButton.JOB_MENU_INFORMATION_BUTTON))
                .name(job.jobDisplayName().value(), NamedTextColor.GOLD, TextDecoration.BOLD)
                .lore(lore.get())
                .build();
    }

    private void placeCell(CellType cellType, CellPosition position, int index) {
        if (cellType instanceof Arrow arrow) {
            addButton(index, new ItemBuilder(CustomMenuButtonItems.toItemStack(
                    JobTreeArrowButton.of(arrow.type(), branchStates(position))))
                    .name(" ")
                    .lore(new ItemLoreBuilder().get())
                    .build());
        } else if (cellType instanceof RootCell) {
            addButton(index, new ItemBuilder(getCustomButtonItemStack(CustomMenuButton.JOB_TREE_ROOT))
                    .name(job.jobDisplayName().value(), NamedTextColor.GOLD, TextDecoration.BOLD)
                    .lore(new ItemLoreBuilder()
                            .append(text("Chaque branche commence par un item à débloquer.", NamedTextColor.GRAY))
                            .get())
                    .build());
        } else if (cellType instanceof SkillCell skillCell) {
            job.talents().findByName(skillCell.talent()).ifPresentOrElse(
                    talent -> placeTalent(talent, index),
                    () -> placeMissingTalent(skillCell, index)
            );
        }
    }

    private Map<Direction, BranchDisplayState> branchStates(CellPosition arrowPosition) {
        Map<Direction, BranchDisplayState> states = new EnumMap<>(Direction.class);
        talentsByBranch.getOrDefault(arrowPosition, Map.of())
                .forEach((direction, talentNames) -> states.put(direction, branchState(talentNames)));
        return states;
    }

    private BranchDisplayState branchState(List<TalentName> talentNames) {
        List<Talent> talents = talentNames.stream()
                .flatMap(talentName -> job.talents().findByName(talentName).stream())
                .toList();
        if (talents.stream().anyMatch(talent -> jobPlayerProgressionService
                .getTalentLevel(playerId, job.jobName(), talent.name()).isUnlocked())) {
            return BranchDisplayState.BOUGHT;
        }
        return talents.stream().anyMatch(talent -> jobPlayerProgressionService
                .isTalentAccessible(playerId, job.jobName(), talent))
                ? BranchDisplayState.ACCESSIBLE
                : BranchDisplayState.LOCKED;
    }

    private void placeMissingTalent(SkillCell skillCell, int index) {
        LOGGER.warn("Talent {} présent dans l'arbre du métier {} mais absent de sa configuration (case {})",
                skillCell.talent().value(), job.jobName().value(), index);
    }

    private void placeTalent(Talent talent, int index) {
        TalentLevel level = jobPlayerProgressionService.getTalentLevel(playerId, job.jobName(), talent.name());
        TalentDisplayState state = displayState(talent, level);

        ItemStack icon = job.talents().isUnlockTalent(talent)
                ? talentIcon(talent)
                : getCustomButtonItemStack(bonusButton(talent.bonus()));
        addButton(index, new ItemBuilder(icon)
                .name(talentDescription.titleOf(talent, state))
                .lore(talentDescription.describe(talent, state))
                .enchanted(level.isGreaterThan(TalentLevel.ZERO))
                .flags(ItemFlag.HIDE_ATTRIBUTES)
                .build(), event -> {
            if (state == TalentDisplayState.UPGRADABLE) {
                buyTalentLevel(talent);
            }
        });
    }

    private static CustomMenuButton bonusButton(Bonus bonus) {
        return switch (bonus) {
            case QUALITY -> CustomMenuButton.JOB_BONUS_QUALITY;
            case LOOT_CHANCE -> CustomMenuButton.JOB_BONUS_LOOT_CHANCE;
            case MONEY -> CustomMenuButton.JOB_BONUS_MONEY;
            case XP -> CustomMenuButton.JOB_BONUS_XP;
        };
    }

    /**
     * Achète le niveau suivant du talent, prévient le joueur du résultat et redessine la fenêtre.
     */
    private void buyTalentLevel(Talent talent) {
        try {
            jobPlayerProgressionService.buyTalentLevel(playerId, job.jobName(), talent);
            viewer.sendMessage(text(purchaseMessage(talent), NamedTextColor.GREEN));
        } catch (JobException refusal) {
            viewer.sendMessage(text(refusalMessage(refusal), NamedTextColor.RED));
        }
        showWindow(rowOffset, columnOffset);
        showItemsFrom(itemOffset);
    }

    private String purchaseMessage(Talent talent) {
        String talentName = talentDescription.nameOf(talent);
        return job.talents().isUnlockTalent(talent)
                ? "« " + talentName + " » débloqué."
                : "« " + talentName + " » amélioré au niveau "
                        + jobPlayerProgressionService.getTalentLevel(playerId, job.jobName(), talent.name()).value() + ".";
    }

    private static String refusalMessage(JobException refusal) {
        return switch (refusal) {
            case TalentMaxLevelReachedException ignored -> "Ce talent est déjà au niveau maximal.";
            case TalentNotAccessibleException ignored -> "Débloque d'abord l'un des talents parents.";
            case NotEnoughTalentPointsException notEnough -> "Il te faut "
                    + JobProgressDescription.pointsOf(notEnough.getPrice().value()) + " de talent, tu en as "
                    + notEnough.getAvailablePoints().value() + ".";
        };
    }

    private TalentDisplayState displayState(Talent talent, TalentLevel level) {
        if (level.isGreaterOrEgalThan(talent.maxLevel())) {
            return TalentDisplayState.MAXED;
        }
        if (!jobPlayerProgressionService.isTalentAccessible(playerId, job.jobName(), talent)) {
            return TalentDisplayState.LOCKED;
        }
        return jobPlayerProgressionService.canBuyTalentLevel(playerId, job.jobName(), talent)
                ? TalentDisplayState.UPGRADABLE
                : TalentDisplayState.TOO_EXPENSIVE;
    }

    /**
     * Donne l'objet configuré pour le talent : l'item ItemsAdder s'il s'agit d'un matériau custom
     * (comme le titane), sinon l'item vanilla du même nom. Une patte de lapin le remplace s'il est absent ou inconnu.
     */
    private ItemStack talentIcon(Talent talent) {
        return Optional.ofNullable(talent.item())
                .map(item -> item.value())
                .filter(name -> !name.isBlank())
                .flatMap(name -> Optional.ofNullable(customItemService.getItemStack(new MaterialName(name))))
                .filter(item -> !item.getType().isAir())
                .orElseGet(() -> new ItemStack(DEFAULT_TALENT_ICON));
    }
}