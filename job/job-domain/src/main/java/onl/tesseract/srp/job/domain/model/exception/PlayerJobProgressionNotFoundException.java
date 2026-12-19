package onl.tesseract.srp.job.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgressionId;

/**
 * Aucune progression n'est enregistrée pour ce joueur dans ce métier.
 */
@Getter
public class PlayerJobProgressionNotFoundException extends RuntimeException {

    private final PlayerJobProgressionId progressionId;

    public PlayerJobProgressionNotFoundException(PlayerJobProgressionId progressionId) {
        super("Job progression not found: " + progressionId);
        this.progressionId = progressionId;
    }
}
