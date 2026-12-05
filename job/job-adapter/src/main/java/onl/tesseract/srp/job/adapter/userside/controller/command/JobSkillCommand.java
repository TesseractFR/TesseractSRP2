package onl.tesseract.srp.job.adapter.userside.controller.command;

import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.srp.common.adapter.SrpCommandInstanceProvider;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.adapter.userside.controller.menu.JobSelectionMenu;
import onl.tesseract.srp.job.adapter.userside.controller.menu.JobSkillMenu;
import onl.tesseract.srp.job.adapter.userside.controller.message.JobMessageFormatter;
import onl.tesseract.srp.job.domain.port.userside.JobPlayerProgressionService;
import onl.tesseract.srp.job.domain.port.userside.JobCatalogService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentPurchaseService;
import onl.tesseract.srp.job.domain.port.userside.JobTalentTreeService;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@Command(name = "jobskill", playerOnly = true)
public class JobSkillCommand extends CommandContext {
    private final JobCatalogService jobCatalogService;
    private final JobPlayerProgressionService jobPlayerProgressionService;
    private final JobTalentTreeService jobTalentTreeService;
    private final JobTalentPurchaseService jobTalentPurchaseService;
    private final JobMessageFormatter jobMessageFormatter;

    public JobSkillCommand(SrpCommandInstanceProvider provider,
                           JobCatalogService jobCatalogService,
                           JobPlayerProgressionService jobPlayerProgressionService,
                           JobTalentTreeService jobTalentTreeService,
                           JobTalentPurchaseService jobTalentPurchaseService,
                           JobMessageFormatter jobMessageFormatter) {
        super(provider);
        this.jobCatalogService = jobCatalogService;
        this.jobPlayerProgressionService = jobPlayerProgressionService;
        this.jobTalentTreeService = jobTalentTreeService;
        this.jobTalentPurchaseService = jobTalentPurchaseService;
        this.jobMessageFormatter = jobMessageFormatter;
    }

    @Command
    public void openMenu(Player sender) {
        new JobSelectionMenu(
                "Compétences de métier",
                jobCatalogService,
                (viewer, job) -> new JobSkillMenu(
                        new PlayerId(viewer.getUniqueId()),
                        job,
                        jobTalentTreeService,
                        jobPlayerProgressionService,
                        jobTalentPurchaseService,
                        jobMessageFormatter
                ).open(viewer)
        ).open(sender);
    }
}
