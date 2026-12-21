package onl.tesseract.srp.mail.domain.model;

import lombok.NonNull;
import onl.tesseract.srp.mail.domain.model.exception.InvalidMailBodyException;

/**
 * Texte d'une lettre. Il peut être vide : le sujet suffit parfois.
 *
 * @param value texte sans espaces au début ni à la fin, au plus {@link #MAX_LENGTH} caractères
 */
public record MailBody(@NonNull String value) {
    /** Longueur maximale, pour que la lettre tienne dans le menu de lecture. */
    public static final int MAX_LENGTH = 500;

    /** @throws InvalidMailBodyException si le texte est trop long : il vient de la saisie du joueur */
    public MailBody {
        value = value.strip();
        if (value.length() > MAX_LENGTH) {
            throw new InvalidMailBodyException(value.length());
        }
    }
}
