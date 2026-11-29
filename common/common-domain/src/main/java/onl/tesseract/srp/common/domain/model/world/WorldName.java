package onl.tesseract.srp.common.domain.model.world;

/**
 * Nom technique d'un monde du serveur.
 *
 * @param value nom du monde, non null et non vide
 */
public record WorldName(String value) {

    public WorldName {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Le nom d'un monde ne peut pas être vide.");
        }
    }
}
