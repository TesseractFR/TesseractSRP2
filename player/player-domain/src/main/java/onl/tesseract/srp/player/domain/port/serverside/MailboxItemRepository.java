package onl.tesseract.srp.player.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.Repository;
import onl.tesseract.srp.player.domain.model.exception.MailboxItemNotFoundException;
import onl.tesseract.srp.player.domain.model.mailbox.MailboxItem;
import onl.tesseract.srp.player.domain.model.mailbox.MailboxItemId;
import onl.tesseract.srp.player.domain.model.mailbox.SerializedItem;

import java.util.List;

/** Port de persistance des boîtes aux lettres. */
public interface MailboxItemRepository extends Repository<MailboxItem, MailboxItemId> {

    /** Ajoute l'objet à la boîte aux lettres du joueur et le renvoie avec son identifiant. */
    MailboxItem create(PlayerId owner, SerializedItem item);

    /**
     * @return l'objet
     * @throws MailboxItemNotFoundException s'il n'est plus dans la boîte
     */
    @Override
    MailboxItem getById(MailboxItemId itemId);

    /** @return les objets qui attendent le joueur, du plus ancien au plus récent, liste vide si aucun */
    List<MailboxItem> findItemsByOwner(PlayerId owner);
}
