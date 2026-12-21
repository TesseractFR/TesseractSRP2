package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.mail.domain.model.MailId;

/** La lettre n'existe pas ou a été supprimée. */
@Getter
public final class MailNotFoundException extends MailException {
    private final MailId mailId;

    public MailNotFoundException(MailId mailId) {
        super("La lettre " + mailId.value() + " n'existe pas");
        this.mailId = mailId;
    }
}
