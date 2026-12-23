package onl.tesseract.srp.mail.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** L'inventaire du joueur n'a pas la place pour l'objet qu'il veut récupérer. */
@Getter
public final class NotEnoughInventorySpaceException extends MailException {
    private final PlayerId player;

    public NotEnoughInventorySpaceException(PlayerId player) {
        super("L'inventaire du joueur " + player.value() + " n'a pas la place pour l'objet");
        this.player = player;
    }
}
