package onl.tesseract.srp.job.domain.model.source;

import lombok.NonNull;

/**
 * Nom de ce qui est exploité dans une source : un type de bloc ou de mob (par exemple {@code IRON_ORE}, {@code SHEEP}).
 *
 * @param value le nom
 */
public record SourceName(@NonNull String value) {

    public SourceName {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Le nom d'une source de métier ne peut pas être vide");
        }
    }
}
