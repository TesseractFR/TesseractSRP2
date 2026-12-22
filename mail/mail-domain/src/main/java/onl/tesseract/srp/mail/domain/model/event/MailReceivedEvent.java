package onl.tesseract.srp.mail.domain.model.event;

import lombok.NonNull;
import onl.tesseract.srp.mail.domain.model.Mail;

/** Une lettre vient d'arriver chez son destinataire, connecté ou non. */
public record MailReceivedEvent(@NonNull Mail mail) {
}
