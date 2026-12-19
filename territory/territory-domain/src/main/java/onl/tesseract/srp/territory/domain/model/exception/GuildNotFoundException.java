package onl.tesseract.srp.territory.domain.model.exception;

import lombok.Getter;
import java.util.UUID;

/**
 * Aucune guilde ne porte cet identifiant.
 */
@Getter
public class GuildNotFoundException extends RuntimeException {

    private final UUID guildId;

    public GuildNotFoundException(UUID guildId) {
        super("Guild not found: " + guildId);
        this.guildId = guildId;
    }
}
