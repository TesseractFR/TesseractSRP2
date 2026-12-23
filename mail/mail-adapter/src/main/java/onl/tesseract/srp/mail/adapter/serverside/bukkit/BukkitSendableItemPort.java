package onl.tesseract.srp.mail.adapter.serverside.bukkit;

import onl.tesseract.srp.contract.adapter.scroll.ContractScrollReader;
import onl.tesseract.srp.mail.adapter.mapper.ItemSnapshotMapper;
import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;
import onl.tesseract.srp.mail.domain.port.serverside.SendableItemPort;
import org.bukkit.block.Container;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.BundleMeta;
import org.springframework.stereotype.Component;

/** Reconnaît les objets interdits dans le courrier d'après les données de l'item. */
@Component
public class BukkitSendableItemPort implements SendableItemPort {

    @Override
    public boolean isSendable(ItemSnapshot item) {
        ItemStack itemStack = ItemSnapshotMapper.toItemStack(item);
        return ContractScrollReader.readContractId(itemStack).isEmpty() && !isFilledContainer(itemStack);
    }

    private static boolean isFilledContainer(ItemStack itemStack) {
        return switch (itemStack.getItemMeta()) {
            case BundleMeta bundle -> bundle.hasItems();
            case BlockStateMeta block when block.hasBlockState() && block.getBlockState() instanceof Container container ->
                    !container.getInventory().isEmpty();
            case null, default -> false;
        };
    }
}
