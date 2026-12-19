package onl.tesseract.srp.job.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButton;
import onl.tesseract.srp.common.adapter.userside.menu.ItemAdderBiMenu;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.exception.JobException;
import onl.tesseract.srp.job.domain.model.exception.NotEnoughTalentPointsException;
import onl.tesseract.srp.job.domain.model.exception.TalentMaxLevelReachedException;
import onl.tesseract.srp.job.domain.model.exception.TalentNotAccessibleException;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentLevel;
import onl.tesseract.srp.job.domain.model.talenttree.Arrow;
import onl.tesseract.srp.job.domain.model.talenttree.CellType;
import onl.tesseract.srp.job.domain.model.talenttree.RootCell;
import onl.tesseract.srp.job.domain.model.talenttree.SkillCell;
import onl.tesseract.srp.job.domain.model.talenttree.TalentTree;
import onl.tesseract.srp.job.domain.model.progression.JobExperienceProgress;
import onl.tesseract.srp.job.domain.port.userside.JobExperienceService;
import onl.tesseract.srp.job.domain.port.userside.JobPlayerProgressionService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentTreeService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

import static net.kyori.adventure.text.Component.text;

/**
 * Menu de l'arbre de talents d'un métier.
 * <p>
 * L'inventaire du haut affiche une fenêtre de six rangées sur neuf colonnes de l'arbre, centrée sur
 * la racine à l'ouverture, sur le fond ItemsAdder {@value #BACKGROUND_ID}. L'inventaire du joueur sert de
 * barre de navigation : une croix de défilement dans les quatre directions autour d'un résumé des points de talent, et un bouton
 * pour fermer.
 */
public class JobSkillMenu extends ItemAdderBiMenu {
    private static final Logger LOGGER = LoggerFactory.getLogger(JobSkillMenu.class);

    private static final String BACKGROUND_ID = "tesseract:job_skill_menu";
    private static final int TITLE_OFFSET = 10;

    private static final int VISIBLE_ROWS = 6;
    private static final int VISIBLE_COLUMNS = 9;
    private static final Material DEFAULT_TALENT_ICON = Material.RABBIT_FOOT;

    private static final int SCROLL_UP_INDEX = 13;
    private static final int SCROLL_LEFT_INDEX = 21;
    private static final int INFORMATION_INDEX = 22;
    private static final int SCROLL_RIGHT_INDEX = 23;
    private static final int SCROLL_DOWN_INDEX = 31;
    private static final int CLOSE_INDEX = 35;

    private final PlayerId playerId;
    private final Job job;
    private final JobTalentTreeService jobTalentTreeService;
    private final JobPlayerProgressionService jobPlayerProgressionService;
    private final JobExperienceService jobExperienceService;
    private final CustomItemService customItemService;

    private TalentTree talentTree;
    private int rowOffset;
    private int columnOffset;

    public JobSkillMenu(PlayerId playerId,
                        Job job,
                        JobTalentTreeService jobTalentTreeService,
                        JobPlayerProgressionService jobPlayerProgressionService,
                        JobExperienceService jobExperienceService,
                        CustomItemService customItemService) {
        super(MenuSize.Six, BACKGROUND_ID, job.jobDisplayName().value(), null, TITLE_OFFSET);
        this.playerId = playerId;
        this.job = job;
        this.jobTalentTreeService = jobTalentTreeService;
        this.jobPlayerProgressionService = jobPlayerProgressionService;
        this.jobExperienceService = jobExperienceService;
        this.customItemService = customItemService;
    }

    @Override
    public void placeButtons(Player viewer) {
        try {
            talentTree = jobTalentTreeService.getTalentTree(job.jobName());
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
    }

    private void showWindowCenteredOnRoot() {
        CellType[][] matrix = talentTree.matrix();
        for (int row = 0; row < matrix.length; row++) {
            for (int column = 0; column < matrix[row].length; column++) {
                if (matrix[row][column] instanceof RootCell) {
                    showWindow(row - VISIBLE_ROWS / 2, column - VISIBLE_COLUMNS / 2);
                    return;
                }
            }
        }
        showWindow(0, 0);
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
                placeCell(matrix[row][column], index);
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
        placeScrollButton(SCROLL_UP_INDEX, CustomMenuButton.MENU_UP_ARROW_BUTTON, "Monter",
                "Affiche les branches du haut", rowOffset < maxRowOffset(), 1, 0);
        placeScrollButton(SCROLL_DOWN_INDEX, CustomMenuButton.MENU_DOWN_ARROW_BUTTON, "Descendre",
                "Affiche les branches du bas", rowOffset > 0, -1, 0);
        placeScrollButton(SCROLL_LEFT_INDEX, CustomMenuButton.MENU_LEFT_ARROW_BUTTON, "Gauche",
                "Affiche les branches de gauche", columnOffset > 0, 0, -1);
        placeScrollButton(SCROLL_RIGHT_INDEX, CustomMenuButton.MENU_RIGHT_ARROW_BUTTON, "Droite",
                "Affiche les branches de droite", columnOffset < maxColumnOffset(), 0, 1);

        addBottomButton(INFORMATION_INDEX, informationItem(), null);

        addBottomButton(CLOSE_INDEX, new ItemBuilder(getCustomButtonItemStack(CustomMenuButton.MENU_CLOSE2_BUTTON))
                .name("Fermer", NamedTextColor.RED)
                .lore(new ItemLoreBuilder().get())
                .build(), event -> close());
    }

    /**
     * Place une flèche de défilement, masquée quand la fenêtre est déjà au bord de l'arbre dans ce sens.
     */
    private void placeScrollButton(int index,
                                   CustomMenuButton button,
                                   String name,
                                   String description,
                                   boolean enabled,
                                   int rowStep,
                                   int columnStep) {
        ItemStack item = new ItemBuilder(getCustomButtonItemStack(button))
                .name(name, NamedTextColor.GRAY)
                .lore(new ItemLoreBuilder().append(description, NamedTextColor.DARK_GRAY).get())
                .build()
                .asQuantity(enabled ? 1 : 0);
        addBottomButton(index, item, event -> showWindow(rowOffset + rowStep, columnOffset + columnStep));
    }

    private ItemStack informationItem() {
        JobExperienceProgress experienceProgress = jobExperienceService.getExperienceProgress(playerId, job.jobName());
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .newline()
                .addField(text("Niveau"), text(experienceProgress.level().value(), NamedTextColor.GOLD))
                .newline()
                .addField(text("XP"), text(experienceText(experienceProgress), NamedTextColor.GREEN))
                .newline()
                .addField(text("Points de talent"), text(jobPlayerProgressionService
                        .getAvailableTalentPoints(playerId, job.jobName()).value(), NamedTextColor.AQUA))
                .newline()
                .addField(text("Rangées"), text(visibleRange(rowOffset, VISIBLE_ROWS, treeHeight()), NamedTextColor.WHITE))
                .newline()
                .addField(text("Colonnes"), text(visibleRange(columnOffset, VISIBLE_COLUMNS, treeWidth()), NamedTextColor.WHITE))
                .newline()
                .newline();
        for (TalentDisplayState state : TalentDisplayState.values()) {
            lore.append("■ ", state.color()).append(state.label(), NamedTextColor.GRAY).newline();
        }

        return new ItemBuilder(getCustomButtonItemStack(CustomMenuButton.MENU_INFORMATION_BUTTON))
                .name(job.jobDisplayName().value(), NamedTextColor.GOLD, TextDecoration.BOLD)
                .lore(lore.get())
                .build();
    }

    /**
     * Donne l'XP affichée : l'XP accumulée sur l'XP requise pour le niveau suivant, ou la mention du niveau maximal.
     */
    private static String experienceText(JobExperienceProgress experienceProgress) {
        if (experienceProgress.maxLevel()) {
            return "Niveau maximal";
        }
        return experienceProgress.experience().value() + " / " + experienceProgress.requiredExperience().value();
    }

    private static String visibleRange(int offset, int visible, int total) {
        return (offset + 1) + " à " + Math.min(total, offset + visible) + " sur " + total;
    }

    private void placeCell(CellType cellType, int index) {
        if (cellType instanceof Arrow arrow) {
            addButton(index, new ItemBuilder(getCustomButtonItemStack(JobTreeArrowButton.of(arrow.type())))
                    .name(" ")
                    .lore(new ItemLoreBuilder().get())
                    .build());
        } else if (cellType instanceof RootCell) {
            addButton(index, new ItemBuilder(Material.DIAMOND_PICKAXE)
                    .name(job.jobDisplayName().value(), NamedTextColor.GOLD, TextDecoration.BOLD)
                    .lore(new ItemLoreBuilder().append("Racine de l'arbre de talents", NamedTextColor.GRAY).get())
                    .flags(ItemFlag.HIDE_ATTRIBUTES)
                    .build());
        } else if (cellType instanceof SkillCell skillCell) {
            job.talents().findByName(skillCell.talent()).ifPresentOrElse(
                    talent -> placeTalent(talent, index),
                    () -> placeMissingTalent(skillCell, index)
            );
        }
    }

    private void placeMissingTalent(SkillCell skillCell, int index) {
        LOGGER.warn("Talent {} présent dans l'arbre du métier {} mais absent de sa configuration (case {})",
                skillCell.talent().value(), job.jobName().value(), index);
    }

    private void placeTalent(Talent talent, int index) {
        TalentLevel level = jobPlayerProgressionService.getTalentLevel(playerId, job.jobName(), talent.name());
        TalentDisplayState state = displayState(talent, level);

        ItemLoreBuilder lore = new ItemLoreBuilder()
                .newline()
                .append(JobBonusDescription.of(talent.bonus()), NamedTextColor.GRAY)
                .newline()
                .newline()
                .addField(text("Niveau"), text(level.value() + " / " + talent.maxLevel().value(), NamedTextColor.WHITE));
        if (level.isUnlocked()) {
            lore.newline().addField(text("Bonus actuel"),
                    text(JobBonusDescription.percentageOf(talent.getValue(level)), NamedTextColor.AQUA));
        }
        if (state != TalentDisplayState.MAXED) {
            lore.newline().addField(text("Niveau suivant"),
                    text(JobBonusDescription.percentageOf(talent.getValue(level.next())), NamedTextColor.AQUA));
            lore.newline().addField(text("Coût"), text(jobPlayerProgressionService.getTalentCost(
                    playerId, job.jobName(), talent).value()
                    + " point(s)", state == TalentDisplayState.UPGRADABLE ? NamedTextColor.GREEN : NamedTextColor.RED));
        }
        lore.newline().newline().append(state.label(), state.color());

        addButton(index, new ItemBuilder(talentIcon(talent))
                .name(talentDisplayName(talent), state.color())
                .lore(lore.get())
                .enchanted(level.isGreaterThan(TalentLevel.ZERO))
                .flags(ItemFlag.HIDE_ATTRIBUTES)
                .build(), event -> {
            if (state == TalentDisplayState.UPGRADABLE) {
                buyTalentLevel(talent);
            }
        });
    }

    /**
     * Achète le niveau suivant du talent, prévient le joueur du résultat et redessine la fenêtre.
     */
    private void buyTalentLevel(Talent talent) {
        try {
            jobPlayerProgressionService.buyTalentLevel(playerId, job.jobName(), talent);
            viewer.sendMessage(text("Talent « " + talentDisplayName(talent) + " » amélioré au niveau "
                    + jobPlayerProgressionService.getTalentLevel(playerId, job.jobName(), talent.name()).value() + ".",
                    NamedTextColor.GREEN));
        } catch (JobException refusal) {
            viewer.sendMessage(text(refusalMessage(refusal), NamedTextColor.RED));
        }
        showWindow(rowOffset, columnOffset);
    }

    private static String refusalMessage(JobException refusal) {
        return switch (refusal) {
            case TalentMaxLevelReachedException ignored -> "Ce talent est déjà au niveau maximal.";
            case TalentNotAccessibleException ignored -> "Débloque d'abord l'un des talents parents.";
            case NotEnoughTalentPointsException notEnough -> "Il te faut " + notEnough.getPrice().value()
                    + " point(s) de talent, tu en as " + notEnough.getAvailablePoints().value() + ".";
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
     * Donne le nom du talent présenté au joueur, par exemple « Blé Doré : Déblocage » ou « Blé Doré : Qualité ».
     */
    private String talentDisplayName(Talent talent) {
        MaterialName item = new MaterialName(talent.item().value());
        String itemName = Optional.ofNullable(customItemService.getCustomMaterial(item))
                .map(material -> material.displayName().value())
                .orElse(item.value());
        return itemName + " : " + (job.talents().isUnlockTalent(talent)
                ? "Déblocage"
                : JobBonusDescription.nameOf(talent.bonus()));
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