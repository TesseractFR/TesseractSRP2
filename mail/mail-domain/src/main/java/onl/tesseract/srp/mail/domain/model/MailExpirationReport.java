package onl.tesseract.srp.mail.domain.model;

import lombok.NonNull;

import java.util.List;

/**
 * Bilan d'une suppression des lettres expirées.
 *
 * @param deletedCount nombre de lettres supprimées
 * @param failures     erreurs des lettres qui n'ont pas pu être supprimées, liste vide si aucune
 */
public record MailExpirationReport(int deletedCount, @NonNull List<RuntimeException> failures) {

    public MailExpirationReport {
        failures = List.copyOf(failures);
    }
}
