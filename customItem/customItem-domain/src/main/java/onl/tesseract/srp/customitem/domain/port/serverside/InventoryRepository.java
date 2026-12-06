package onl.tesseract.srp.customitem.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.customitem.domain.model.CustomItem;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.model.PartialCustomItem;

import java.util.Map;
import java.util.UUID;

public interface InventoryRepository {
    int getCustomQuantity(UUID player, CustomItem customItem);

    int getVanillaQuantity(UUID player, MaterialName materialName);

    void removeCustomItem(UUID player, CustomItem customItem, int amount);

    void removeVanillaItem(UUID player, MaterialName materialName, int amount);

    void addCustomItem(UUID player, CustomItem customItem, int amount);

    void addVanillaItem(UUID player, MaterialName materialName, int amount);

    Map<PartialCustomItem, ItemQuantity> getItemQuantities(PlayerId playerId);
}
