package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.mail.domain.model.MailSubject;

/** Le sujet saisi par le joueur est vide ou trop long. */
@Getter
public final class InvalidMailSubjectException extends MailException {
    private final String subject;

    public InvalidMailSubjectException(String subject) {
        super("Le sujet d'une lettre n'est pas vide et fait au plus " + MailSubject.MAX_LENGTH + " caractères : \"" + subject + "\"");
        this.subject = subject;
    }
}
