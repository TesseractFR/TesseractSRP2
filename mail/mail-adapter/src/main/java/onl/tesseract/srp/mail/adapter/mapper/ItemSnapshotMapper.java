package onl.tesseract.srp.mail.adapter.mapper;

import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;
import org.bukkit.inventory.ItemStack;

/** Convertit les piles d'items Bukkit en piles figées du domaine et inversement, sans rien perdre de l'item. */
public final class ItemSnapshotMapper {

    private ItemSnapshotMapper() {
    }

    public static ItemSnapshot toSnapshot(ItemStack itemStack) {
        return new ItemSnapshot(itemStack.serializeAsBytes());
    }

    /** @return une nouvelle pile, que l'appelant peut modifier */
    public static ItemStack toItemStack(ItemSnapshot snapshot) {
        return ItemStack.deserializeBytes(snapshot.data());
    }
}
