package onl.tesseract.srp.mail.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;

import java.util.List;

/** Port d'accès à l'inventaire d'un joueur connecté, pour les objets joints aux lettres. */
public interface MailInventoryPort {

    /** @return {@code true} si l'inventaire a la place pour toute la pile */
    boolean hasSpaceFor(PlayerId player, ItemSnapshot item);

    /** Donne la pile au joueur. L'appelant vérifie au préalable qu'il a la place. */
    void give(PlayerId player, ItemSnapshot item);

    /** @return {@code true} si l'inventaire contient toutes ces piles à la fois */
    boolean hasItems(PlayerId player, List<ItemSnapshot> items);

    /** Retire ces piles de l'inventaire. L'appelant vérifie au préalable qu'elles y sont. */
    void take(PlayerId player, List<ItemSnapshot> items);
}
