package onl.tesseract.srp.mail.adapter.userside.controller.menu;

import onl.tesseract.srp.mail.adapter.mapper.ItemSnapshotMapper;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Objets que le joueur a choisi de joindre à la lettre qu'il écrit. Ils restent dans son inventaire jusqu'à l'envoi :
 * abandonner la lettre, se déconnecter ou un arrêt du serveur ne fait donc rien perdre.
 */
public class MailAttachmentSelection {
    /** Copie des piles choisies, par case de l'inventaire, dans l'ordre du choix. */
    private final Map<Integer, ItemStack> itemsBySlot = new LinkedHashMap<>();

    /** Choisit la pile de cette case. */
    public void add(int slot, ItemStack itemStack) {
        itemsBySlot.put(slot, itemStack.clone());
    }

    /** Ne joint plus la pile de cette case. Sans effet si elle n'est pas choisie. */
    public void remove(int slot) {
        itemsBySlot.remove(slot);
    }

    public boolean contains(int slot) {
        return itemsBySlot.containsKey(slot);
    }

    /** @return {@code true} si la lettre ne peut pas porter un objet de plus */
    public boolean isFull() {
        return itemsBySlot.size() >= Mail.MAX_ATTACHMENTS;
    }

    public int size() {
        return itemsBySlot.size();
    }

    /** Oublie les piles qui ont changé ou quitté leur case depuis le choix. */
    public void removeChangedItems(Inventory inventory) {
        itemsBySlot.entrySet().removeIf(entry -> !entry.getValue().equals(inventory.getItem(entry.getKey())));
    }

    /** @return une copie des piles choisies, par case de l'inventaire, dans l'ordre du choix */
    public Map<Integer, ItemStack> getItemsBySlot() {
        return new LinkedHashMap<>(itemsBySlot);
    }

    /** @return les piles choisies, prêtes à être envoyées */
    public List<ItemSnapshot> toSnapshots() {
        return itemsBySlot.values().stream().map(ItemSnapshotMapper::toSnapshot).toList();
    }
}
