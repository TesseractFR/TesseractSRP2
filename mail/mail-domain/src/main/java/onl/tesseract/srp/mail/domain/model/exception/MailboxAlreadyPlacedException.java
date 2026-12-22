package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.mail.domain.model.mailbox.Mailbox;

/** Le joueur essaie de poser une deuxième boîte aux lettres. */
@Getter
public final class MailboxAlreadyPlacedException extends MailException {
    private final Mailbox existingMailbox;

    public MailboxAlreadyPlacedException(Mailbox existingMailbox) {
        super("Le joueur " + existingMailbox.owner().value() + " a déjà une boîte aux lettres : " + existingMailbox.location());
        this.existingMailbox = existingMailbox;
    }
}
