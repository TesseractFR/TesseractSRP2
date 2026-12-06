package onl.tesseract.srp.job.domain.model;

/**
 * Nom technique d'un métier, identique au nom de son fichier de configuration et au client des contrats.
 *
 * @param value le nom, non vide
 */
public record JobName(String value) {
    public JobName {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Le nom d'un métier ne peut pas être vide.");
        }
    }
}
