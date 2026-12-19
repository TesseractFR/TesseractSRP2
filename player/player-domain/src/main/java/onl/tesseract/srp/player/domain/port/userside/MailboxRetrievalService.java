package onl.tesseract.srp.player.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.domain.model.exception.MailboxItemNotFoundException;
import onl.tesseract.srp.player.domain.model.exception.NotEnoughInventorySpaceException;
import onl.tesseract.srp.player.domain.model.mailbox.MailboxItem;
import onl.tesseract.srp.player.domain.model.mailbox.MailboxItemId;
import onl.tesseract.srp.player.domain.port.serverside.ItemReceptionPort;
import onl.tesseract.srp.player.domain.port.serverside.MailboxItemRepository;

import java.util.List;

/**
 * Rend aux joueurs connectés les objets de leur boîte aux lettres, quand ils ont la place. Un objet est retiré de la
 * boîte avant d'être donné : une erreur entre les deux ne peut pas le dupliquer.
 */
public class MailboxRetrievalService {
    private final MailboxItemRepository mailboxItemRepository;
    private final ItemReceptionPort itemReceptionPort;

    public MailboxRetrievalService(@NonNull MailboxItemRepository mailboxItemRepository,
                                   @NonNull ItemReceptionPort itemReceptionPort) {
        this.mailboxItemRepository = mailboxItemRepository;
        this.itemReceptionPort = itemReceptionPort;
    }

    /** @return les objets qui attendent le joueur, du plus ancien au plus récent, liste vide si aucun */
    public List<MailboxItem> findItemsByOwner(PlayerId owner) {
        return mailboxItemRepository.findItemsByOwner(owner);
    }

    /** @return nombre d'objets qui attendent le joueur */
    public int countItems(PlayerId owner) {
        return mailboxItemRepository.findItemsByOwner(owner).size();
    }

    /**
     * Rend un objet à son propriétaire.
     *
     * @throws MailboxItemNotFoundException si l'objet n'est plus dans la boîte
     * @throws NotEnoughInventorySpaceException si l'inventaire n'a pas la place : l'objet reste dans la boîte
     */
    public void retrieve(MailboxItemId itemId) {
        MailboxItem mailboxItem = mailboxItemRepository.getById(itemId);
        if (!itemReceptionPort.hasSpaceFor(mailboxItem.owner(), mailboxItem.item())) {
            throw new NotEnoughInventorySpaceException(mailboxItem.owner());
        }
        moveToInventory(mailboxItem);
    }

    /**
     * Rend au joueur tous les objets qui rentrent dans son inventaire, du plus ancien au plus récent.
     *
     * @return nombre d'objets rendus ; les autres restent dans la boîte
     */
    public int retrieveAll(PlayerId owner) {
        int retrievedCount = 0;
        for (MailboxItem mailboxItem : mailboxItemRepository.findItemsByOwner(owner)) {
            if (itemReceptionPort.hasSpaceFor(owner, mailboxItem.item())) {
                moveToInventory(mailboxItem);
                retrievedCount++;
            }
        }
        return retrievedCount;
    }

    private void moveToInventory(MailboxItem mailboxItem) {
        mailboxItemRepository.deleteById(mailboxItem.id());
        itemReceptionPort.give(mailboxItem.owner(), mailboxItem.item());
    }
}
