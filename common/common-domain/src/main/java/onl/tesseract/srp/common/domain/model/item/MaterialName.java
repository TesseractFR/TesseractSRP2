package onl.tesseract.srp.common.domain.model.item;

public record MaterialName(
        String value
) {
    public MaterialName {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Le nom d'un matériau ne peut pas être vide.");
        }
    }
}
