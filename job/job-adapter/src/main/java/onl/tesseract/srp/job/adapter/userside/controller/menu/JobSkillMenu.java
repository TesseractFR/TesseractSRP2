package onl.tesseract.srp.job.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.menu.InventoryHeadIcons;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.menu.BiMenu;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talenttree.Arrow;
import onl.tesseract.srp.job.domain.model.talenttree.ArrowType;
import onl.tesseract.srp.job.domain.model.talenttree.CellType;
import onl.tesseract.srp.job.domain.model.talenttree.RootCell;
import onl.tesseract.srp.job.domain.model.talenttree.SkillCell;
import onl.tesseract.srp.job.domain.model.talenttree.TalentTree;
import onl.tesseract.srp.job.domain.port.userside.JobPlayerProgressionService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentTreeService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class JobSkillMenu extends BiMenu {
    private final PlayerId playerId;
    private final Job job;
    private final JobTalentTreeService jobTalentTreeService;
    private final JobPlayerProgressionService jobPlayerProgressionService;

    private TalentTree talentTree;
    private int scroll;

    public JobSkillMenu(PlayerId playerId,
                        Job job,
                        JobTalentTreeService jobTalentTreeService,
                        JobPlayerProgressionService jobPlayerProgressionService) {
        super(MenuSize.Six, Component.text("Compétences"), null);
        this.playerId = playerId;
        this.job = job;
        this.jobTalentTreeService = jobTalentTreeService;
        this.jobPlayerProgressionService = jobPlayerProgressionService;
    }

    @Override
    public void placeButtons(Player viewer) {
        try {
            talentTree = jobTalentTreeService.getTalentTree(job.jobName());
        } catch (Exception exception) {
            log.error("Failed to open skill menu for job {}", job, exception);
            viewer.sendMessage(Component.text(
                    "Une erreur est survenue lors de l'ouverture du menu. Veuillez contacter un administrateur.",
                    NamedTextColor.RED
            ));
            close();
            return;
        }

        openScroll(0);
    }

    private void openScroll(int scroll) {
        clearTop();
        this.scroll = scroll;

        CellType[][] matrix = talentTree.matrix();
        int maxHeight = Math.min(matrix.length, 6 + scroll);
        for (int row = scroll; row < maxHeight; row++) {
            for (int column = 0; column < matrix[row].length; column++) {
                int index = column + ((5 - (row - scroll)) * 9);
                placeCell(matrix[row][column], index);
            }
        }

        addBottomButton(13, new ItemBuilder(Material.PLAYER_HEAD)
                .customHead(InventoryHeadIcons.UP_ARROW.getData(), null)
                .name("Monter", NamedTextColor.GRAY)
                .build(), _ -> {
            if (this.scroll < talentTree.matrix().length - 1) {
                openScroll(this.scroll + 1);
            }
        });

        addBottomButton(21, new ItemBuilder(Material.PLAYER_HEAD)
                .customHead(InventoryHeadIcons.LEFT_ARROW_LOG.getData(), null)
                .name("Gauche", NamedTextColor.GRAY)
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
                openScroll(this.scroll - 1);
            }
        });
    }

    private void placeCell(CellType cellType, int index) {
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
                    talent -> placeTalent(talent, index),
                    () -> placeMissingTalent(skillCell, index)
            );
        }
    }

    private void placeMissingTalent(SkillCell skillCell, int index) {
        log.warn("Talent {} présent dans l'arbre du métier {} mais absent de sa configuration (case {})",
                skillCell.talent().value(), job.jobName().value(), index);
    }

    private void placeTalent(Talent talent, int index) {
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .newline()
                .append(JobBonusDescription.of(talent.bonus()))
                .newline();

        if (jobPlayerProgressionService.getTalentLevel(
                playerId, job.jobName(), talent.name()) > 0) {
            lore.append("Acquis", NamedTextColor.GREEN);
        } else {
            NamedTextColor color = jobPlayerProgressionService.canPurchaseTalent(
                    playerId, job.jobName(), talent
            ) ? NamedTextColor.BLUE : NamedTextColor.RED;
            jobPlayerProgressionService.findNextTalentPrice(playerId, job.jobName(), talent)
                    .ifPresent(price -> lore.append("Coût", color)
                            .append(" : " + price.value(), NamedTextColor.GRAY));
            if (!jobPlayerProgressionService.isTalentAvailable(
                    playerId, job.jobName(), talent
            )) {
                lore.newline().append("Bloqué", NamedTextColor.RED);
            }
        }

        addButton(index, new ItemBuilder(Material.RABBIT_FOOT)
                .name(talent.name().value())
                .lore(lore.get())
                .build());
    }
}
