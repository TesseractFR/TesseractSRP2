package onl.tesseract.srp.job.adapter.userside.controller.command;

import onl.tesseract.commandBuilder.annotation.Argument;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.lib.command.argument.IntegerCommandArgument;
import onl.tesseract.lib.command.argument.PlayerArg;
import onl.tesseract.lib.command.argument.StringArg;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.adapter.userside.controller.message.JobMessageFormatter;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.JobExperience;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.exception.JobException;
import onl.tesseract.srp.job.domain.port.userside.JobCatalogService;
import onl.tesseract.srp.job.domain.port.userside.JobExperienceService;
import onl.tesseract.srp.job.domain.port.userside.JobPlayerProgressionService;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Commandes staff des métiers, sous {@code /staffSrp job}. */
@org.springframework.stereotype.Component
@Command(name = "job")
public class JobStaffCommand {
    private final JobCatalogService jobCatalogService;
    private final JobExperienceService jobExperienceService;
    private final JobPlayerProgressionService jobPlayerProgressionService;
    private final JobMessageFormatter jobMessageFormatter;

    public JobStaffCommand(JobCatalogService jobCatalogService,
                           JobExperienceService jobExperienceService,
                           JobPlayerProgressionService jobPlayerProgressionService,
                           JobMessageFormatter jobMessageFormatter) {
        this.jobCatalogService = jobCatalogService;
        this.jobExperienceService = jobExperienceService;
        this.jobPlayerProgressionService = jobPlayerProgressionService;
        this.jobMessageFormatter = jobMessageFormatter;
    }

    @Command(name = "xp", description = "Donner de l'expérience de métier à un joueur")
    public void giveExperience(@Argument("joueur") PlayerArg playerArg,
                               @Argument("metier") StringArg jobArg,
                               @Argument("quantite") IntegerCommandArgument amountArg,
                               CommandSender sender) {
        int amount = amountArg.get();
        if (amount <= 0) {
            sender.sendMessage(jobMessageFormatter.formatStaffInvalidAmount());
            return;
        }
        Player target = playerArg.get();
        PlayerId targetId = new PlayerId(target.getUniqueId());
        JobName jobName = new JobName(jobArg.get());
        try {
            Job job = jobCatalogService.getJob(jobName);
            jobExperienceService.addExperience(targetId, jobName, new JobExperience(amount));
            sender.sendMessage(jobMessageFormatter.formatStaffExperienceGiven(target.getName(), job, amount,
                    jobPlayerProgressionService.getProgression(targetId, jobName)));
        } catch (JobException refusal) {
            sender.sendMessage(jobMessageFormatter.formatRefusal(refusal));
        }
    }
}
