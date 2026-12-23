package onl.tesseract.srp.mail.adapter.serverside.bukkit;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.mapper.ItemSnapshotMapper;
import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;
import onl.tesseract.srp.mail.domain.port.serverside.MailInventoryPort;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Lit et modifie l'inventaire d'un joueur connecté, sans l'armure ni la main secondaire. Les vérifications jouent
 * l'opération sur une copie de l'inventaire : elles suivent donc exactement les règles d'empilement du jeu.
 */
@Component
public class BukkitMailInventoryPort implements MailInventoryPort {

    @Override
    public boolean hasSpaceFor(PlayerId player, ItemSnapshot item) {
        return copyStorage(getInventory(player)).addItem(ItemSnapshotMapper.toItemStack(item)).isEmpty();
    }

    @Override
    public void give(PlayerId player, ItemSnapshot item) {
        getInventory(player).addItem(ItemSnapshotMapper.toItemStack(item));
    }

    @Override
    public boolean hasItems(PlayerId player, List<ItemSnapshot> items) {
        return copyStorage(getInventory(player)).removeItem(toItemStacks(items)).isEmpty();
    }

    @Override
    public void take(PlayerId player, List<ItemSnapshot> items) {
        getInventory(player).removeItem(toItemStacks(items));
    }

    private static Inventory copyStorage(PlayerInventory inventory) {
        ItemStack[] storage = inventory.getStorageContents();
        Inventory copy = Bukkit.createInventory(null, storage.length);
        copy.setStorageContents(Arrays.stream(storage)
                .map(itemStack -> Optional.ofNullable(itemStack).map(ItemStack::clone).orElse(null))
                .toArray(ItemStack[]::new));
        return copy;
    }

    private static ItemStack[] toItemStacks(List<ItemSnapshot> items) {
        return items.stream().map(ItemSnapshotMapper::toItemStack).toArray(ItemStack[]::new);
    }

    private static PlayerInventory getInventory(PlayerId player) {
        return Optional.ofNullable(Bukkit.getPlayer(player.value()))
                .map(Player::getInventory)
                .orElseThrow(() -> new IllegalStateException("Le joueur " + player.value() + " n'est pas connecté"));
    }
}
