package onl.tesseract.srp.market.adapter.serverside.bukkit;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.contract.domain.port.userside.ContractScrollService;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
import onl.tesseract.srp.market.adapter.serverside.contract.ContractIdMapper;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionInventoryPort;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Retire et donne les objets de l'hôtel des ventes. Un lot d'items custom est recréé par {@link CustomItemService}
 * à partir de son matériau, de sa qualité et de sa quantité ; un parchemin est recréé par {@link ContractScrollService}
 * à partir de son contrat.
 */
@Component
public class BukkitAuctionInventoryPort implements AuctionInventoryPort {

    private static final int DEFAULT_MAX_STACK_SIZE = 64;

    private final CustomItemService customItemService;
    private final ContractScrollService contractScrollService;

    public BukkitAuctionInventoryPort(CustomItemService customItemService, ContractScrollService contractScrollService) {
        this.customItemService = customItemService;
        this.contractScrollService = contractScrollService;
    }

    @Override
    public List<CustomItemLot> findCustomItemLotsByPlayer(PlayerId player) {
        List<CustomItemLot> lots = new ArrayList<>();
        for (MaterialName material : customItemService.getCustomMaterials().keySet()) {
            for (Quality quality : Quality.values()) {
                ItemQuantity quantity = countItems(player, material, quality);
                if (!quantity.isZero()) {
                    lots.add(new CustomItemLot(material, quality, quantity));
                }
            }
        }
        return lots;
    }

    @Override
    public List<ContractScroll> findContractScrollsByPlayer(PlayerId player) {
        return contractScrollService.findValidContractsByHolder(player).stream()
                .map(contract -> new ContractScroll(ContractIdMapper.toMarket(contract.id())))
                .toList();
    }

    @Override
    public boolean hasItem(PlayerId player, AuctionItem item) {
        return switch (item) {
            case CustomItemLot(MaterialName lotMaterial, Quality lotQuality, ItemQuantity lotQuantity) ->
                    !countItems(player, lotMaterial, lotQuality).isLessThan(lotQuantity);
            case ContractScroll(ContractId contractId) -> contractScrollService.hasScroll(player, ContractIdMapper.toContractModule(contractId));
        };
    }

    /** Seules les cases vides comptent : une pile entamée peut être d'une autre qualité. */
    @Override
    public boolean hasSpaceFor(PlayerId player, AuctionItem item) {
        return switch (item) {
            case CustomItemLot lot -> countEmptySlots(player) * getMaxStackSize(lot.material()) >= lot.quantity().value();
            case ContractScroll _ -> contractScrollService.canReceiveScroll(player);
        };
    }

    @Override
    public void remove(PlayerId player, AuctionItem item) {
        switch (item) {
            case CustomItemLot(MaterialName lotMaterial, Quality lotQuality, ItemQuantity lotQuantity) ->
                    customItemService.removeItem(player.value(), lotMaterial, lotQuality, lotQuantity.value());
            case ContractScroll(ContractId contractId) -> contractScrollService.removeScroll(player, ContractIdMapper.toContractModule(contractId));
        }
    }

    @Override
    public void give(PlayerId player, AuctionItem item) {
        switch (item) {
            case CustomItemLot(MaterialName lotMaterial, Quality lotQuality, ItemQuantity lotQuantity) ->
                    customItemService.addItem(player.value(), lotMaterial, lotQuality, lotQuantity.value());
            case ContractScroll(ContractId contractId) -> contractScrollService.giveScroll(player, ContractIdMapper.toContractModule(contractId));
        }
    }

    /** Un item retiré de la configuration depuis sa mise en vente n'a plus d'ItemStack : on compte une pile standard. */
    @Override
    public int getMaxStackSize(MaterialName material) {
        return Optional.ofNullable(customItemService.getItemStack(material))
                .map(ItemStack::getMaxStackSize)
                .orElse(DEFAULT_MAX_STACK_SIZE);
    }

    private ItemQuantity countItems(PlayerId player, MaterialName material, Quality quality) {
        return new ItemQuantity(customItemService.getItemQuantity(player.value(), material, quality));
    }

    private static long countEmptySlots(PlayerId player) {
        return Arrays.stream(getOnlinePlayer(player).getInventory().getStorageContents())
                .filter(stack -> stack == null || stack.getType().isAir())
                .count();
    }

    private static Player getOnlinePlayer(PlayerId player) {
        return Optional.ofNullable(Bukkit.getPlayer(player.value()))
                .orElseThrow(() -> new IllegalStateException("Le joueur " + player.value() + " n'est pas connecté"));
    }
}
