package onl.tesseract.srp.customitem.domain.port.serverside;

import onl.tesseract.srp.customitem.domain.model.CustomItem;
import onl.tesseract.srp.customitem.domain.model.CustomMaterial;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import org.bukkit.inventory.ItemStack;

public interface CustomItemRepository {
    ItemStack toCustomItemStack(CustomMaterial customMaterial);

    ItemStack toVanillaItemStack(MaterialName materialName);

    ItemStack toItemStack(CustomItem customItem);

}
