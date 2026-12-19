package onl.tesseract.srp.player.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.domain.model.mailbox.SerializedItem;

/** Port de remise d'un item dans l'inventaire d'un joueur connecté. */
public interface ItemReceptionPort {

    /** @return {@code true} si l'inventaire du joueur peut recevoir toute la pile */
    boolean hasSpaceFor(PlayerId playerId, SerializedItem item);

    /** Met la pile dans l'inventaire du joueur. L'appelant vérifie au préalable la place avec {@link #hasSpaceFor}. */
    void give(PlayerId playerId, SerializedItem item);
}
