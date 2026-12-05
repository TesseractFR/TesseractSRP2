package onl.tesseract.srp.job.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.menu.InventoryHeadIcons;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.menu.BiMenu;
import onl.tesseract.srp.job.adapter.userside.controller.message.JobMessageFormatter;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobProgressionCurve;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import onl.tesseract.srp.job.domain.model.exception.JobException;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talenttree.Arrow;
import onl.tesseract.srp.job.domain.model.talenttree.ArrowType;
import onl.tesseract.srp.job.domain.model.talenttree.CellType;
import onl.tesseract.srp.job.domain.model.talenttree.RootCell;
import onl.tesseract.srp.job.domain.model.talenttree.SkillCell;
import onl.tesseract.srp.job.domain.model.talenttree.TalentTree;
import onl.tesseract.srp.job.domain.port.userside.JobPlayerProgressionService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentPurchaseService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentTreeService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import lombok.extern.slf4j.Slf4j;

import java.io.UncheckedIOException;
import java.util.Optional;

/**
 * Arbre de talents d'un métier : un clic sur un talent achète son niveau suivant. Le bas du menu montre le
 * niveau, l'expérience et les points disponibles du joueur dans le métier.
 */
@Slf4j
public class JobSkillMenu extends BiMenu {
    private static final int PROGRESSION_SLOT = 22;

    private final PlayerId playerId;
    private final Job job;
    private final JobTalentTreeService jobTalentTreeService;
    private final JobPlayerProgressionService jobPlayerProgressionService;
    private final JobTalentPurchaseService jobTalentPurchaseService;
    private final JobMessageFormatter jobMessageFormatter;

    private TalentTree talentTree;
    private int scroll;

    public JobSkillMenu(PlayerId playerId,
                        Job job,
                        JobTalentTreeService jobTalentTreeService,
                        JobPlayerProgressionService jobPlayerProgressionService,
                        JobTalentPurchaseService jobTalentPurchaseService,
                        JobMessageFormatter jobMessageFormatter) {
        super(MenuSize.Six, Component.text("Compétences"), null);
        this.playerId = playerId;
        this.job = job;
        this.jobTalentTreeService = jobTalentTreeService;
        this.jobPlayerProgressionService = jobPlayerProgressionService;
        this.jobTalentPurchaseService = jobTalentPurchaseService;
        this.jobMessageFormatter = jobMessageFormatter;
    }

    @Override
    public void placeButtons(Player viewer) {
        Optional<TalentTree> foundTalentTree;
        try {
            foundTalentTree = jobTalentTreeService.findTalentTree(job.jobName());
        } catch (InvalidJobConfigurationException | UncheckedIOException exception) {
            log.error("Arbre de talents illisible pour le métier {}", job.jobName().value(), exception);
            viewer.sendMessage(jobMessageFormatter.formatTalentTreeUnreadable());
            close();
            return;
        }
        foundTalentTree.ifPresentOrElse(
                tree -> {
                    talentTree = tree;
                    openScroll(viewer, 0);
                },
                () -> {
                    log.error("Aucun arbre de talents pour le métier {}", job.jobName().value());
                    viewer.sendMessage(jobMessageFormatter.formatTalentTreeNotFound());
                    close();
                });
    }

    private void openScroll(Player viewer, int scroll) {
        clearTop();
        this.scroll = scroll;
        PlayerJobProgression progression = jobPlayerProgressionService.getProgression(playerId, job.jobName());

        CellType[][] matrix = talentTree.matrix();
        int maxHeight = Math.min(matrix.length, 6 + scroll);
        for (int row = scroll; row < maxHeight; row++) {
            for (int column = 0; column < matrix[row].length; column++) {
                int index = column + ((5 - (row - scroll)) * 9);
                placeCell(viewer, matrix[row][column], index, progression);
            }
        }

        addBottomButton(13, new ItemBuilder(Material.PLAYER_HEAD)
                .customHead(InventoryHeadIcons.UP_ARROW.getData(), null)
                .name("Monter", NamedTextColor.GRAY)
                .build(), _ -> {
            if (this.scroll < talentTree.matrix().length - 1) {
                openScroll(viewer, this.scroll + 1);
            }
        });

        addBottomButton(21, new ItemBuilder(Material.PLAYER_HEAD)
                .customHead(InventoryHeadIcons.LEFT_ARROW_LOG.getData(), null)
                .name("Gauche", NamedTextColor.GRAY)
                .build(), null);

        addBottomButton(PROGRESSION_SLOT, new ItemBuilder(Material.EXPERIENCE_BOTTLE)
                .name(job.jobDisplayName().value() + " - niveau " + progression.getLevel().value(), NamedTextColor.GOLD)
                .lore(describeProgression(progression).get())
                .build(), null);

        addBottomButton(23, new ItemBuilder(Material.PLAYER_HEAD)
                .customHead(InventoryHeadIcons.RIGHT_ARROW_LOG.getData(), null)
                .name("Droite", NamedTextColor.GRAY)
                .build(), null);

        addBottomButton(31, new ItemBuilder(Material.PLAYER_HEAD)
                .customHead(InventoryHeadIcons.DOWN_ARROW.getData(), null)
                .name("Descendre", NamedTextColor.GRAY)
                .build(), _ -> {
            if (this.scroll > 0) {
                openScroll(viewer, this.scroll - 1);
            }
        });
    }

    private ItemLoreBuilder describeProgression(PlayerJobProgression progression) {
        JobProgressionCurve curve = job.progression();
        ItemLoreBuilder lore = new ItemLoreBuilder().newline();
        if (curve.isMaxLevel(progression.getLevel())) {
            lore.append("Niveau maximal atteint", NamedTextColor.GREEN);
        } else {
            lore.append("Expérience : " + progression.getExperience().value() + " / "
                    + curve.experienceToLevelUp(progression.getLevel()).value(), NamedTextColor.GRAY);
        }
        return lore.newline()
                .append("Points de talent : " + progression.getAvailableTalentPoints().value(), NamedTextColor.AQUA);
    }

    private void placeCell(Player viewer, CellType cellType, int index, PlayerJobProgression progression) {
        if (cellType instanceof Arrow(ArrowType arrowType)) {
            addButton(index, new ItemBuilder(Material.STONE_BUTTON)
                    .name(" ")
                    .customModelData(JobArrowModelData.of(arrowType))
                    .build());
        } else if (cellType instanceof RootCell) {
            addButton(index, new ItemBuilder(Material.DIAMOND_PICKAXE)
                    .name(job.jobDisplayName().value())
                    .build());
        } else if (cellType instanceof SkillCell skillCell) {
            job.talents().findByName(skillCell.talent()).ifPresentOrElse(
                    talent -> placeTalent(viewer, talent, index, progression),
                    () -> placeMissingTalent(skillCell, index)
            );
        }
    }

    private void placeMissingTalent(SkillCell skillCell, int index) {
        log.warn("Talent {} présent dans l'arbre du métier {} mais absent de sa configuration (case {})",
                skillCell.talent().value(), job.jobName().value(), index);
    }

    private void placeTalent(Player viewer, Talent talent, int index, PlayerJobProgression progression) {
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .newline()
                .append(JobBonusDescription.of(talent.bonus()))
                .newline();
        if (talent.maxLevel() > 1) {
            lore.append("Niveau : " + progression.getTalentLevel(talent.name()) + "/" + talent.maxLevel(),
                    NamedTextColor.GRAY).newline();
        }
        progression.findNextTalentPrice(talent).ifPresentOrElse(price -> {
            boolean canPurchase = progression.canPurchaseTalent(talent);
            lore.append("Coût", canPurchase ? NamedTextColor.BLUE : NamedTextColor.RED)
                    .append(" : " + price.value(), NamedTextColor.GRAY);
            if (!progression.isTalentAvailable(talent)) {
                lore.newline().append("Bloqué", NamedTextColor.RED);
            } else if (canPurchase) {
                lore.newline(2).append("» Clique pour acheter", NamedTextColor.YELLOW);
            }
        }, () -> lore.append("Acquis", NamedTextColor.GREEN));

        addButton(index, new ItemBuilder(Material.RABBIT_FOOT)
                .name(talent.name().value())
                .lore(lore.get())
                .build(), _ -> purchaseTalent(viewer, talent));
    }

    private void purchaseTalent(Player viewer, Talent talent) {
        try {
            jobTalentPurchaseService.purchaseTalent(playerId, job.jobName(), talent.name());
            viewer.sendMessage(jobMessageFormatter.formatTalentPurchased(talent,
                    jobPlayerProgressionService.getTalentLevel(playerId, job.jobName(), talent.name())));
        } catch (JobException refusal) {
            viewer.sendMessage(jobMessageFormatter.formatRefusal(refusal));
        }
        openScroll(viewer, scroll);
    }
}
