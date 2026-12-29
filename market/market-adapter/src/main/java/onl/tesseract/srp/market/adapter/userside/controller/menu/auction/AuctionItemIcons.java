package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.display.QualityDisplay;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import onl.tesseract.srp.contract.domain.port.userside.ContractScrollService;
import onl.tesseract.srp.customitem.domain.model.CustomMaterial;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
import onl.tesseract.srp.market.adapter.serverside.contract.ContractIdMapper;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static net.kyori.adventure.text.Component.text;

/**
 * Noms et icônes des objets de l'hôtel des ventes. L'apparence d'un item custom vient du module customItem ;
 * un matériau retiré de sa configuration depuis la mise en vente s'affiche avec une icône neutre et son identifiant.
 * Un parchemin s'affiche comme dans l'inventaire, par {@link AuctionScrollDisplay}.
 */
@org.springframework.stereotype.Component
public class AuctionItemIcons {
    /** Nom d'un parchemin dont le contrat vient de disparaître. */
    private static final String UNKNOWN_SCROLL_NAME = "Contrat";

    private final CustomItemService customItemService;
    private final ContractScrollService contractScrollService;

    public AuctionItemIcons(CustomItemService customItemService, ContractScrollService contractScrollService) {
        this.customItemService = customItemService;
        this.contractScrollService = contractScrollService;
    }

    /** @return le nom du matériau custom, tel que configuré dans le module customItem */
    public String getDisplayName(MaterialName material) {
        return Optional.ofNullable(customItemService.getCustomMaterial(material))
                .map(CustomMaterial::displayName)
                .map(MaterialName::value)
                .orElse(material.value());
    }

    /** @return l'icône d'un objet de l'hôtel des ventes : ce qu'il est, puis {@code lore} */
    public ItemStack createIcon(AuctionItem item, List<Component> lore) {
        return switch (item) {
            case CustomItemLot lot -> createLotIcon(lot, lore);
            case ContractScroll(ContractId contractId) -> createScrollIcon(contractId, lore);
        };
    }

    private ItemStack createLotIcon(CustomItemLot lot, List<Component> lore) {
        List<Component> lines = new ArrayList<>(new ItemLoreBuilder()
                .addField(text("Qualité"), formatQuality(lot.quality()))
                .addField(text("Quantité"), text(lot.quantity().value(), NamedTextColor.WHITE))
                .get());
        lines.addAll(lore);
        ItemStack base = Optional.ofNullable(customItemService.getItemStack(lot.material())).orElseGet(() -> new ItemStack(Material.PAPER));
        ItemStack icon = MarketMenuIcons.createIcon(base, text(getDisplayName(lot.material()), NamedTextColor.GOLD), lines);
        icon.setAmount(Math.min(lot.quantity().value(), icon.getMaxStackSize()));
        return icon;
    }

    private ItemStack createScrollIcon(ContractId contractId, List<Component> lore) {
        List<Component> lines = new ArrayList<>(findContract(contractId).map(AuctionScrollDisplay::createDescription).orElse(List.of()));
        lines.addAll(lore);
        return MarketMenuIcons.createIcon(ContractScrollItems.BASE_SCROLL, text(getScrollName(contractId), NamedTextColor.GOLD), lines);
    }

    private String getScrollName(ContractId contractId) {
        return findContract(contractId).map(AuctionScrollDisplay::getName).orElse(UNKNOWN_SCROLL_NAME);
    }

    private Optional<Contract> findContract(ContractId contractId) {
        return contractScrollService.findValidContract(ContractIdMapper.toContractModule(contractId));
    }

    private static Component formatQuality(Quality quality) {
        QualityDisplay display = QualityDisplay.from(quality);
        return text(display.label(), display.color());
    }
}
