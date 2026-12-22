package onl.tesseract.srp.job.adapter.userside.controller.menu;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButton;
import onl.tesseract.srp.common.adapter.userside.menu.ItemAdderBiMenu;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.progression.JobExperienceProgress;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.port.userside.JobCatalogService;
import onl.tesseract.srp.job.domain.port.userside.JobExperienceService;
import onl.tesseract.srp.job.domain.port.userside.JobPlayerProgressionService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentBonusService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentTreeService;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Comparator;
import java.util.List;

import static net.kyori.adventure.text.Component.text;

/**
 * Menu d'entrée des métiers : un panneau par métier, par ordre alphabétique, qui ouvre son arbre de talents.
 * <p>
 * Le fond ItemsAdder {@value #BACKGROUND_ID} dessine les huit panneaux et le titre. Le nombre affiché sur l'icône
 * d'un métier est le niveau du joueur, et l'icône brille quand il a des points de talent à dépenser.
 */
public class JobSelectionMenu extends ItemAdderBiMenu {

    private static final Logger LOGGER = LoggerFactory.getLogger(JobSelectionMenu.class);

    private static final String BACKGROUND_ID = "tesseract:job_selection_menu";
    /** Cases des panneaux dessinés sur le fond. */
    private static final int[] JOB_INDEXES = {10, 12, 14, 16, 37, 39, 41, 43};
    private static final int INFORMATION_INDEX = 22;
    private static final int CLOSE_INDEX = 35;

    private final PlayerId playerId;
    private final JobCatalogService jobCatalogService;
    private final JobTalentTreeService jobTalentTreeService;
    private final JobPlayerProgressionService jobPlayerProgressionService;
    private final JobExperienceService jobExperienceService;
    private final JobTalentBonusService jobTalentBonusService;
    private final CustomItemService customItemService;

    public JobSelectionMenu(PlayerId playerId,
                            JobCatalogService jobCatalogService,
                            JobTalentTreeService jobTalentTreeService,
                            JobPlayerProgressionService jobPlayerProgressionService,
                            JobExperienceService jobExperienceService,
                            JobTalentBonusService jobTalentBonusService,
                            CustomItemService customItemService) {
        super(MenuSize.Six, BACKGROUND_ID, "", null, 0);
        this.playerId = playerId;
        this.jobCatalogService = jobCatalogService;
        this.jobTalentTreeService = jobTalentTreeService;
        this.jobPlayerProgressionService = jobPlayerProgressionService;
        this.jobExperienceService = jobExperienceService;
        this.jobTalentBonusService = jobTalentBonusService;
        this.customItemService = customItemService;
    }

    @Override
    public void placeButtons(Player viewer) {
        List<Job> jobs = jobCatalogService.findAllJobs().stream()
                .sorted(Comparator.comparing(job -> job.jobDisplayName().value()))
                .toList();
        if (jobs.size() > JOB_INDEXES.length) {
            LOGGER.warn("{} métiers pour {} panneaux dans le menu : les derniers ne sont pas affichés",
                    jobs.size(), JOB_INDEXES.length);
        }
        for (int position = 0; position < Math.min(jobs.size(), JOB_INDEXES.length); position++) {
            placeJob(jobs.get(position), JOB_INDEXES[position], viewer);
        }
        placeInformation();
        addBottomButton(CLOSE_INDEX, new ItemBuilder(getCustomButtonItemStack(CustomMenuButton.JOB_MENU_CLOSE_BUTTON))
                .name("Fermer", NamedTextColor.RED)
                .build(), event -> close());
    }

    private void placeJob(Job job, int index, Player viewer) {
        JobExperienceProgress progress = jobExperienceService.getExperienceProgress(playerId, job.jobName());
        TalentPoints talentPoints = jobPlayerProgressionService.getAvailableTalentPoints(playerId, job.jobName());
        addButton(index, new ItemBuilder(customItemService.getItemStack(job.icon()))
                .name(job.jobDisplayName().value(), NamedTextColor.GOLD, TextDecoration.BOLD)
                .lore(JobProgressDescription.describe(progress, talentPoints)
                        .newline()
                        .action()
                        .append(text(" Clique pour voir tes talents", NamedTextColor.YELLOW))
                        .get())
                .amount(progress.level().value())
                .enchanted(talentPoints.value() > 0)
                .flags(ItemFlag.HIDE_ATTRIBUTES)
                .build(), event -> openTalentTree(job, viewer));
    }

    private void openTalentTree(Job job, Player viewer) {
        new JobSkillMenu(playerId, job, jobTalentTreeService, jobPlayerProgressionService, jobExperienceService,
                jobTalentBonusService, customItemService, this).open(viewer);
    }

    private void placeInformation() {
        addBottomButton(INFORMATION_INDEX,
                new ItemBuilder(getCustomButtonItemStack(CustomMenuButton.JOB_MENU_INFORMATION_BUTTON))
                        .name("Comment ça marche ?", NamedTextColor.GOLD, TextDecoration.BOLD)
                        .lore(new ItemLoreBuilder()
                                .newline()
                                .append(text("1. ", NamedTextColor.GOLD))
                                .append(text("Débloque un item dans l'arbre d'un métier.", NamedTextColor.GRAY))
                                .newline()
                                .append(text("2. ", NamedTextColor.GOLD))
                                .append(text("Récolte cet item pour gagner de l'XP.", NamedTextColor.GRAY))
                                .newline()
                                .append(text("3. ", NamedTextColor.GOLD))
                                .append(text("Chaque niveau donne 1 point de talent.", NamedTextColor.GRAY))
                                .newline(2)
                                .append(text("Le nombre sur l'icône est ton niveau.", NamedTextColor.GRAY))
                                .newline()
                                .append(text("Une icône qui brille : des points à dépenser !", NamedTextColor.GREEN))
                                .get())
                        .build(), null);
    }
}
