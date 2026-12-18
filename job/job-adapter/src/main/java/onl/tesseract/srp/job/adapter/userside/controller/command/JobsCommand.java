package onl.tesseract.srp.job.adapter.userside.controller.command;

import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.commandBuilder.annotation.CommandBody;
import onl.tesseract.srp.common.adapter.SrpCommandInstanceProvider;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
import onl.tesseract.srp.job.adapter.userside.controller.menu.JobSelectionMenu;
import onl.tesseract.srp.job.adapter.userside.controller.menu.JobSkillMenu;
import onl.tesseract.srp.job.domain.port.userside.JobExperienceService;
import onl.tesseract.srp.job.domain.port.userside.JobPlayerProgressionService;
import onl.tesseract.srp.job.domain.port.userside.JobCatalogService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentTreeService;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@Command(name = "jobs", playerOnly = true)
public class JobsCommand extends CommandContext {
    private final JobCatalogService jobCatalogService;
    private final JobPlayerProgressionService jobPlayerProgressionService;
    private final JobExperienceService jobExperienceService;
    private final JobTalentTreeService jobTalentTreeService;
    private final CustomItemService customItemService;


    public JobsCommand(SrpCommandInstanceProvider provider, JobCatalogService jobCatalogService, JobPlayerProgressionService jobPlayerProgressionService, JobExperienceService jobExperienceService, JobTalentTreeService jobTalentTreeService, CustomItemService customItemService) {
        super(provider);
        this.jobCatalogService = jobCatalogService;
        this.jobPlayerProgressionService = jobPlayerProgressionService;
        this.jobExperienceService = jobExperienceService;
        this.jobTalentTreeService = jobTalentTreeService;
        this.customItemService = customItemService;
    }

    @CommandBody
    public void openMenu(Player sender) {
        new JobSelectionMenu(
                "Métiers",
                jobCatalogService,
                (viewer, job) -> new JobSkillMenu(
                        new PlayerId(viewer.getUniqueId()),
                        job,
                        jobTalentTreeService,
                        jobPlayerProgressionService,
                        jobExperienceService,
                        customItemService
                ).open(viewer)
        ).open(sender);
    }
}
