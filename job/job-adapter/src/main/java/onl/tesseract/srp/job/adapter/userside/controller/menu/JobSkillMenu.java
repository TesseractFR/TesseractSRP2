package onl.tesseract.srp.job.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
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
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceType;
import onl.tesseract.srp.job.domain.model.talent.Bonus;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentLevel;
import onl.tesseract.srp.job.domain.model.talenttree.Arrow;
import onl.tesseract.srp.job.domain.model.talenttree.CellType;
import onl.tesseract.srp.job.domain.model.talenttree.RootCell;
import onl.tesseract.srp.job.domain.model.talenttree.SkillCell;
import onl.tesseract.srp.job.domain.model.talenttree.TalentTree;
import onl.tesseract.srp.job.domain.port.userside.JobExperienceService;
import onl.tesseract.srp.job.domain.port.userside.JobPlayerProgressionService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentTreeService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

import static net.kyori.adventure.text.Component.text;

/**
 * Menu de l'arbre de talents d'un métier.
 * <p>
 * L'inventaire du haut affiche une fenêtre de six rangées sur neuf colonnes de l'arbre, centrée sur
 * la racine à l'ouverture, sur le fond ItemsAdder {@value #BACKGROUND_ID}. L'inventaire du joueur sert de
 * barre de navigation : une croix de défilement dans les quatre directions autour d'un résumé de la progression,
 * un bouton pour revenir au menu précédent et un bouton pour fermer.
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
                        CustomItemService customItemService,
                        Menu previous) {
        super(MenuSize.Six, BACKGROUND_ID, job.jobDisplayName().value(), TITLE_COLOR, previous, TITLE_OFFSET);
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
        placeScrollButton(SCROLL_UP_INDEX, CustomMenuButton.JOB_MENU_UP_BUTTON, "Monter",
                "Voir les talents du haut", rowOffset < maxRowOffset(), 1, 0);
        placeScrollButton(SCROLL_DOWN_INDEX, CustomMenuButton.JOB_MENU_DOWN_BUTTON, "Descendre",
                "Voir les talents du bas", rowOffset > 0, -1, 0);
        placeScrollButton(SCROLL_LEFT_INDEX, CustomMenuButton.JOB_MENU_LEFT_BUTTON, "Aller à gauche",
                "Voir les talents de gauche", columnOffset > 0, 0, -1);
        placeScrollButton(SCROLL_RIGHT_INDEX, CustomMenuButton.JOB_MENU_RIGHT_BUTTON, "Aller à droite",
                "Voir les talents de droite", columnOffset < maxColumnOffset(), 0, 1);

        addBottomButton(INFORMATION_INDEX, informationItem(), null);

        addBottomButton(BACK_INDEX, new ItemBuilder(getCustomButtonItemStack(CustomMenuButton.JOB_MENU_BACK_BUTTON))
                .name("Retour aux métiers", NamedTextColor.GOLD)
                .build(), event -> getPrevious().open(viewer));

        addBottomButton(CLOSE_INDEX, new ItemBuilder(getCustomButtonItemStack(CustomMenuButton.JOB_MENU_CLOSE_BUTTON))
                .name("Fermer", NamedTextColor.RED)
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
                .name(name, NamedTextColor.GOLD)
                .lore(new ItemLoreBuilder().append(text(description, NamedTextColor.GRAY)).get())
                .build()
                .asQuantity(enabled ? 1 : 0);
        addBottomButton(index, item, event -> showWindow(rowOffset + rowStep, columnOffset + columnStep));
    }

    private ItemStack informationItem() {
        ItemLoreBuilder lore = JobProgressDescription.describe(
                        jobExperienceService.getExperienceProgress(playerId, job.jobName()),
                        jobPlayerProgressionService.getAvailableTalentPoints(playerId, job.jobName()))
                .newline();
        for (TalentDisplayState state : TalentDisplayState.values()) {
            lore.append(text("■ ", state.color())).append(text(state.label(), NamedTextColor.GRAY)).newline();
        }

        return new ItemBuilder(getCustomButtonItemStack(CustomMenuButton.JOB_MENU_INFORMATION_BUTTON))
                .name(job.jobDisplayName().value(), NamedTextColor.GOLD, TextDecoration.BOLD)
                .lore(lore.get())
                .build();
    }

    private void placeCell(CellType cellType, int index) {
        if (cellType instanceof Arrow arrow) {
            addButton(index, new ItemBuilder(getCustomButtonItemStack(JobTreeArrowButton.of(arrow.type())))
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
        if (job.talents().isUnlockTalent(talent)) {
            appendSources(lore, job.sources().findSourcesByMaterial(talent.item()));
        }
        lore.newline().newline().append(state.label(), state.color());

        ItemStack icon = job.talents().isUnlockTalent(talent)
                ? talentIcon(talent)
                : getCustomButtonItemStack(bonusButton(talent.bonus()));
        addButton(index, new ItemBuilder(icon)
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

    private static CustomMenuButton bonusButton(Bonus bonus) {
        return switch (bonus) {
            case QUALITY -> CustomMenuButton.JOB_BONUS_QUALITY;
            case LOOT_CHANCE -> CustomMenuButton.JOB_BONUS_LOOT_CHANCE;
            case MONEY -> CustomMenuButton.JOB_BONUS_MONEY;
            case XP -> CustomMenuButton.JOB_BONUS_XP;
        };
    }

    private static void appendSources(ItemLoreBuilder lore, List<Source> sources) {
        lore.newline().append(text("Comment l'obtenir :", NamedTextColor.GRAY)).newline();
        for (SourceType type : sources.stream().map(Source::type).distinct().toList()) {
            List<Component> names = sources.stream()
                    .filter(source -> source.type() == type)
                    .map(JobSkillMenu::sourceName)
                    .toList();
            lore.bullet().addField(text(actionName(type)),
                    Component.join(JoinConfiguration.commas(true), names).color(NamedTextColor.WHITE));
        }
        lore.append(text("Seulement en monde ressource", NamedTextColor.DARK_GRAY));
    }

    private static String actionName(SourceType type) {
        return switch (type) {
            case BLOCK -> "Casser";
            case KILL -> "Tuer";
            case SHEAR -> "Tondre";
            case FISH -> "Pêcher";
        };
    }

    private static Component sourceName(Source source) {
        return switch (source.type()) {
            case BLOCK -> translatedName("block", source);
            case KILL, SHEAR, FISH -> translatedName("entity", source);
        };
    }

    private static Component translatedName(String category, Source source) {
        String name = source.name().value().toLowerCase();
        // Sans nom de repli, la ligne serait coupée d'après la longueur de la clé
        return Component.translatable(category + ".minecraft." + name, name.replace('_', ' '));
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