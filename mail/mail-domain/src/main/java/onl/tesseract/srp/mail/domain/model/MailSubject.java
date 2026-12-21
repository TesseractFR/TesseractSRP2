package onl.tesseract.srp.mail.domain.model;

import lombok.NonNull;
import onl.tesseract.srp.mail.domain.model.exception.InvalidMailSubjectException;

/**
 * Sujet d'une lettre, affiché dans la liste du courrier.
 *
 * @param value texte sans espaces au début ni à la fin, entre 1 et {@link #MAX_LENGTH} caractères
 */
public record MailSubject(@NonNull String value) {
    /** Longueur maximale, pour que le sujet tienne sur une ligne de la liste du courrier. */
    public static final int MAX_LENGTH = 32;

    /** @throws InvalidMailSubjectException si le sujet est vide ou trop long : il vient de la saisie du joueur */
    public MailSubject {
        value = value.strip();
        if (value.isEmpty() || value.length() > MAX_LENGTH) {
            throw new InvalidMailSubjectException(value);
        }
    }
}
