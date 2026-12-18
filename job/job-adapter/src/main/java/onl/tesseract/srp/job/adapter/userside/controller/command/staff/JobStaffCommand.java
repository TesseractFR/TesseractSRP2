package onl.tesseract.srp.job.adapter.userside.controller.command.staff;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.commandBuilder.annotation.Argument;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.lib.command.argument.OfflineUUIDPlayerArg;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.adapter.userside.controller.command.argument.JobArg;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.port.userside.JobPlayerProgressionService;
import org.bukkit.command.CommandSender;

@Command(name = "job")
@org.springframework.stereotype.Component
public class JobStaffCommand {

    private final JobPlayerProgressionService jobPlayerProgressionService;

    public JobStaffCommand(JobPlayerProgressionService jobPlayerProgressionService) {
        this.jobPlayerProgressionService = jobPlayerProgressionService;
    }

    @Command(name = "resetTalents",
            description = "Réinitialiser les talents d'un joueur dans un métier et lui rendre ses points")
    public void resetTalents(@Argument("player") OfflineUUIDPlayerArg playerArg, @Argument("job") JobArg jobArg,
                             CommandSender sender) {
        Job job = jobArg.get();
        jobPlayerProgressionService.resetTalents(new PlayerId(playerArg.get().getUniqueId()), job.jobName());
        sender.sendMessage(Component.text("Talents du métier " + job.jobDisplayName().value()
                + " réinitialisés, points rendus au joueur", NamedTextColor.GREEN));
    }
}
