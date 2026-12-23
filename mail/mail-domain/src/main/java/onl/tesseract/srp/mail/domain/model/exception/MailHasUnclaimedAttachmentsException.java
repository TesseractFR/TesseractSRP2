package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.mail.domain.model.MailId;

/** Le joueur essaie de supprimer une lettre qui contient encore des objets. */
@Getter
public final class MailHasUnclaimedAttachmentsException extends MailException {
    private final MailId mailId;

    public MailHasUnclaimedAttachmentsException(MailId mailId) {
        super("La lettre " + mailId.value() + " contient encore des objets");
        this.mailId = mailId;
    }
}
