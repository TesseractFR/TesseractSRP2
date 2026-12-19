package onl.tesseract.srp.player.domain.model.mailbox;

import lombok.NonNull;

/**
 * Pile d'items sous forme de texte. Le domaine ne sait pas ce qu'elle contient : item vanilla, item custom, parchemin…
 * Les adapters la créent et la relisent.
 */
public record SerializedItem(@NonNull String value) {

    public SerializedItem {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Un item sérialisé ne peut pas être vide");
        }
    }
}
