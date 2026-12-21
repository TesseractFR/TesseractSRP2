package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.mail.domain.model.MailBody;

/** Le texte saisi par le joueur est trop long. */
@Getter
public final class InvalidMailBodyException extends MailException {
    private final int length;

    public InvalidMailBodyException(int length) {
        super("Le texte d'une lettre fait au plus " + MailBody.MAX_LENGTH + " caractères : " + length);
        this.length = length;
    }
}
