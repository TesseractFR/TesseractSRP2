package onl.tesseract.srp.mail.adapter.userside.controller.menu;

import onl.tesseract.srp.mail.adapter.userside.controller.message.MailMessageFormatter;
import onl.tesseract.srp.mail.domain.port.userside.MailDeletionService;
import onl.tesseract.srp.mail.domain.port.userside.MailReadingService;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

/** Ouvre la boîte aux lettres d'un joueur. {@code /courrier} et le clic sur le meuble passent par ici, pour se comporter pareil. */
@Component
public class MailboxOpener {
    private final MailReadingService mailReadingService;
    private final MailDeletionService mailDeletionService;
    private final MailMessageFormatter mailMessageFormatter;

    public MailboxOpener(MailReadingService mailReadingService, MailDeletionService mailDeletionService,
                         MailMessageFormatter mailMessageFormatter) {
        this.mailReadingService = mailReadingService;
        this.mailDeletionService = mailDeletionService;
        this.mailMessageFormatter = mailMessageFormatter;
    }

    /** Ouvre au joueur sa propre boîte, comme s'il cliquait sur celle de son campement. */
    public void openOwnMailbox(Player owner) {
        new MailboxMenu(mailReadingService, mailDeletionService, mailMessageFormatter).open(owner);
    }
}
