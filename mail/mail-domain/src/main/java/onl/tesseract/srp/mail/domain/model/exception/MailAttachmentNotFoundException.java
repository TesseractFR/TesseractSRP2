package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.mail.domain.model.MailId;
import onl.tesseract.srp.mail.domain.model.attachment.MailAttachmentId;

/** L'objet n'est plus dans la lettre : il a déjà été récupéré. */
@Getter
public final class MailAttachmentNotFoundException extends MailException {
    private final MailId mailId;
    private final MailAttachmentId attachmentId;

    public MailAttachmentNotFoundException(MailId mailId, MailAttachmentId attachmentId) {
        super("L'objet " + attachmentId.value() + " n'est plus dans la lettre " + mailId.value());
        this.mailId = mailId;
        this.attachmentId = attachmentId;
    }
}
