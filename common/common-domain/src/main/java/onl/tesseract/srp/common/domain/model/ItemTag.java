package onl.tesseract.srp.common.domain.model;

/**
 * Identifiant d'un objet personnalisé.
 *
 * @param value identifiant de l'objet, non null et non vide
 */
public record ItemTag(
    String value
) {

    public ItemTag {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Le tag d'un objet ne peut pas être vide.");
        }
    }
}
