package onl.tesseract.srp.territory.domain.model.exception;

import lombok.Getter;
import java.util.UUID;

/**
 * Aucun campement n'appartient à ce joueur.
 */
@Getter
public class CampementNotFoundException extends RuntimeException {

    private final UUID ownerId;

    public CampementNotFoundException(UUID ownerId) {
        super("Campement not found: " + ownerId);
        this.ownerId = ownerId;
    }
}
