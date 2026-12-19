package onl.tesseract.srp.player.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** L'inventaire du joueur n'a pas la place pour l'objet à recevoir. */
@Getter
public class NotEnoughInventorySpaceException extends RuntimeException {
    private final PlayerId playerId;

    public NotEnoughInventorySpaceException(PlayerId playerId) {
        super("L'inventaire du joueur " + playerId.value() + " n'a pas assez de place");
        this.playerId = playerId;
    }
}
