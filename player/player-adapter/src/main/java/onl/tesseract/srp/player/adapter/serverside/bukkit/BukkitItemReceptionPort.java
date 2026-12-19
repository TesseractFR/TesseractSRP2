package onl.tesseract.srp.player.adapter.serverside.bukkit;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.adapter.mapper.SerializedItemMapper;
import onl.tesseract.srp.player.domain.model.mailbox.SerializedItem;
import onl.tesseract.srp.player.domain.port.serverside.ItemReceptionPort;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Remet les items dans l'inventaire Bukkit du joueur. */
@Component
public class BukkitItemReceptionPort implements ItemReceptionPort {

    @Override
    public boolean hasSpaceFor(PlayerId playerId, SerializedItem item) {
        ItemStack received = SerializedItemMapper.toItemStack(item);
        int freeSpace = 0;
        for (ItemStack stack : getInventory(playerId).getStorageContents()) {
            if (stack == null || stack.isEmpty()) {
                return true;
            }
            if (stack.isSimilar(received)) {
                freeSpace += Math.max(0, stack.getMaxStackSize() - stack.getAmount());
            }
        }
        return freeSpace >= received.getAmount();
    }

    @Override
    public void give(PlayerId playerId, SerializedItem item) {
        getInventory(playerId).addItem(SerializedItemMapper.toItemStack(item));
    }

    private static PlayerInventory getInventory(PlayerId playerId) {
        return Optional.ofNullable(Bukkit.getPlayer(playerId.value()))
                .orElseThrow(() -> new IllegalStateException("Le joueur " + playerId.value() + " n'est pas connecté"))
                .getInventory();
    }
}
