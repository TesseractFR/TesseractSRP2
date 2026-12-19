package onl.tesseract.srp.customitem.domain.port.userside;

import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.customitem.domain.model.CustomItem;
import onl.tesseract.srp.customitem.domain.model.CustomMaterial;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.model.PartialCustomItem;
import onl.tesseract.srp.customitem.domain.port.serverside.CustomItemRepository;
import onl.tesseract.srp.customitem.domain.port.serverside.CustumMaterialRepository;
import onl.tesseract.srp.customitem.domain.port.serverside.InventoryRepository;
import onl.tesseract.srp.customitem.domain.port.serverside.ItemDropPort;
import onl.tesseract.srp.customitem.domain.port.serverside.MoneyRepository;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

public class CustomItemService {

    private final CustumMaterialRepository custumMaterialRepository;
    private final InventoryRepository inventoryRepository;
    private final CustomItemRepository customItemRepository;
    private final MoneyRepository moneyRepository;
    private final ItemDropPort itemDropPort;

    private final Map<MaterialName, CustomMaterial> customItems = new HashMap<>();

    public CustomItemService(CustumMaterialRepository custumMaterialRepository, InventoryRepository inventoryRepository, CustomItemRepository customItemRepository, MoneyRepository moneyRepository, ItemDropPort itemDropPort) {
        this.custumMaterialRepository = custumMaterialRepository;
        this.inventoryRepository = inventoryRepository;
        this.customItemRepository = customItemRepository;
        this.moneyRepository = moneyRepository;
        this.itemDropPort = itemDropPort;
        loadAll();
    }

    public void loadAll() {
        customItems.clear();
        for (CustomMaterial material : custumMaterialRepository.findAll()) {
            customItems.put(material.name(), material);
        }
    }

    public boolean isCustomMaterial(MaterialName itemMaterial) {
        return customItems.containsKey(itemMaterial);
    }

    public CustomMaterial getCustomMaterial(MaterialName itemMaterial) {
        return customItems.get(itemMaterial);
    }

    public int getItemQuantity(UUID player, MaterialName materialName, Quality quality) {
        if (isCustomMaterial(materialName)) {
            CustomMaterial customMaterial = getCustomMaterial(materialName);
            CustomItem customItem = new CustomItem(customMaterial, quality);
            return inventoryRepository.getCustomQuantity(player, customItem);
        }
        return inventoryRepository.getVanillaQuantity(player, materialName);
    }

    public Map<PartialCustomItem, ItemQuantity> getItemQuantities(PlayerId playerId) {
         return inventoryRepository.getItemQuantities(playerId);
    }

    public ItemQuantity getItemQuantityAtLeast(PlayerId playerId, MaterialName materialName, Quality quality) {
        return sumAtLeast(getItemQuantities(playerId), new PartialCustomItem(materialName, quality));
    }

    /**
     * Compte, pour chaque item demandé, les unités du même matériau dont la qualité est au moins celle demandée.
     * L'inventaire n'est lu qu'une fois, et chaque item demandé a une quantité, nulle s'il est absent.
     */
    public Map<PartialCustomItem, ItemQuantity> getItemQuantitiesAtLeast(PlayerId playerId, Set<PartialCustomItem> items) {
        Map<PartialCustomItem, ItemQuantity> ownedQuantities = getItemQuantities(playerId);
        Map<PartialCustomItem, ItemQuantity> itemQuantities = new HashMap<>();
        for (PartialCustomItem item : items) {
            itemQuantities.put(item, sumAtLeast(ownedQuantities, item));
        }
        return Map.copyOf(itemQuantities);
    }

    /** Somme des quantités possédées du matériau de l'item, à une qualité au moins égale à la sienne. */
    private ItemQuantity sumAtLeast(Map<PartialCustomItem, ItemQuantity> ownedQuantities, PartialCustomItem minimalItem) {
        ItemQuantity quantity = new ItemQuantity(0);
        for (Map.Entry<PartialCustomItem, ItemQuantity> entry : ownedQuantities.entrySet()) {
            PartialCustomItem ownedItem = entry.getKey();
            if (ownedItem.materialName().equals(minimalItem.materialName())
                    && ownedItem.quality().isAtLeast(minimalItem.quality())) {
                quantity = quantity.add(entry.getValue());
            }
        }
        return quantity;
    }


    public void addItem(UUID player, MaterialName materialName, Quality quality, int amount) {
        if (isCustomMaterial(materialName)) {
            CustomMaterial customMaterial = getCustomMaterial(materialName);
            CustomItem customItem = new CustomItem(customMaterial, quality);
            inventoryRepository.addCustomItem(player, customItem, amount);
        } else {
            inventoryRepository.addVanillaItem(player, materialName, amount);
        }
    }

    public void removeItem(UUID player, MaterialName materialName, Quality quality, int amount) {
        if (isCustomMaterial(materialName)) {
            CustomMaterial customMaterial = getCustomMaterial(materialName);
            CustomItem customItem = new CustomItem(customMaterial, quality);
            inventoryRepository.removeCustomItem(player, customItem, amount);
        } else {
            inventoryRepository.removeVanillaItem(player, materialName, amount);
        }
    }

    /**
     * Fait tomber un item custom au sol, comme du butin vanilla : n'importe quel joueur peut le ramasser.
     *
     * @param materialName le matériau custom
     * @param quality      la qualité de l'item
     * @param coordinate   la position où il tombe
     */
    public void dropCustomItem(MaterialName materialName, Quality quality, Coordinate coordinate) {
        itemDropPort.dropCustomItem(new CustomItem(getCustomMaterial(materialName), quality), coordinate);
    }

    public Map<MaterialName, CustomMaterial> getCustomMaterials() {
        return customItems;
    }

    public ItemStack getItemStack(MaterialName materialName) {
        if(isCustomMaterial(materialName))
            return customItemRepository.toCustomItemStack(getCustomMaterial(materialName));
        return customItemRepository.toVanillaItemStack(materialName);
    }

    public MoneyValue getMoneyValue(MaterialName materialName,Quality quality) {
        return moneyRepository.getValue(materialName, quality);
    }

    public boolean hasMoneyValue(MaterialName materialName) {
        return moneyRepository.hasValue(materialName);
    }
}
