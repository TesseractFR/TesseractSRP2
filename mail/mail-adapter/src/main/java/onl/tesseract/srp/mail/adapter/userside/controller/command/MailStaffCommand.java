package onl.tesseract.srp.mail.adapter.userside.controller.command;

import onl.tesseract.commandBuilder.annotation.Argument;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.lib.command.argument.OfflineUUIDPlayerArg;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.userside.controller.dialog.MailWriter;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

/** Permet au staff d'écrire à un joueur, connecté ou non, au nom du serveur. */
@Component
@Command(name = "courrier", playerOnly = true)
public class MailStaffCommand {
    private final MailWriter mailWriter;

    public MailStaffCommand(MailWriter mailWriter) {
        this.mailWriter = mailWriter;
    }

    @Command(name = "envoyer", description = "Écrire une lettre à un joueur au nom du serveur", playerOnly = true)
    public void send(@Argument("joueur") OfflineUUIDPlayerArg playerArg, Player sender) {
        mailWriter.writeAsStaff(sender, new PlayerId(playerArg.get().getUniqueId()));
    }
}
