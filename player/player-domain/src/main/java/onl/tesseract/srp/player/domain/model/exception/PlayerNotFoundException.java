package onl.tesseract.srp.player.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;

/**
 * Aucun profil SRP n'est enregistré pour ce joueur.
 */
@Getter
public class PlayerNotFoundException extends RuntimeException {

    private final PlayerId playerId;

    public PlayerNotFoundException(PlayerId playerId) {
        super("SRP player not found: " + playerId);
        this.playerId = playerId;
    }
}
