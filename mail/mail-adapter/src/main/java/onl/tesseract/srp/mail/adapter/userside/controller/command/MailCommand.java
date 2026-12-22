package onl.tesseract.srp.mail.adapter.userside.controller.command;

import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.commandBuilder.annotation.CommandBody;
import onl.tesseract.commandBuilder.annotation.Perm;
import onl.tesseract.srp.common.adapter.SrpCommandInstanceProvider;
import onl.tesseract.srp.mail.adapter.userside.controller.menu.MailboxOpener;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

/** Ouvre à distance la boîte aux lettres du joueur, pour ceux qui ont la permission. */
@Component
@Command(name = "courrier", permission = @Perm("tesseract.srp.mail"), playerOnly = true)
public class MailCommand extends CommandContext {
    private final MailboxOpener mailboxOpener;

    public MailCommand(SrpCommandInstanceProvider provider, MailboxOpener mailboxOpener) {
        super(provider);
        this.mailboxOpener = mailboxOpener;
    }

    @CommandBody
    public void openMailbox(Player sender) {
        mailboxOpener.openOwnMailbox(sender);
    }
}
