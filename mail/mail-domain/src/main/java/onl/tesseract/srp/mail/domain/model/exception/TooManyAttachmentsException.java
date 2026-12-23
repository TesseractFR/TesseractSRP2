package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.mail.domain.model.Mail;

/** La lettre porte trop d'objets. */
@Getter
public final class TooManyAttachmentsException extends MailException {
    private final int attachmentCount;

    public TooManyAttachmentsException(int attachmentCount) {
        super("Une lettre porte au plus " + Mail.MAX_ATTACHMENTS + " objets : " + attachmentCount);
        this.attachmentCount = attachmentCount;
    }
}
