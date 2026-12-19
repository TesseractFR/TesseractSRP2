package onl.tesseract.srp.player.adapter.userside.controller.commands;

import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.CommandInstanceProvider;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.commandBuilder.annotation.CommandBody;
import onl.tesseract.srp.player.adapter.userside.controller.menu.MailboxMenu;
import onl.tesseract.srp.player.adapter.userside.controller.message.MailboxMessageFormatter;
import onl.tesseract.srp.player.domain.port.userside.MailboxRetrievalService;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

/** Ouvre la boîte aux lettres du joueur. */
@Component
@Command(name = "mailbox", playerOnly = true)
public class MailboxCommand extends CommandContext {
    private final MailboxRetrievalService mailboxRetrievalService;
    private final MailboxMessageFormatter mailboxMessageFormatter;

    public MailboxCommand(CommandInstanceProvider provider, MailboxRetrievalService mailboxRetrievalService,
                          MailboxMessageFormatter mailboxMessageFormatter) {
        super(provider);
        this.mailboxRetrievalService = mailboxRetrievalService;
        this.mailboxMessageFormatter = mailboxMessageFormatter;
    }

    @CommandBody
    public void openMailbox(Player sender) {
        new MailboxMenu(mailboxRetrievalService, mailboxMessageFormatter).open(sender);
    }
}
