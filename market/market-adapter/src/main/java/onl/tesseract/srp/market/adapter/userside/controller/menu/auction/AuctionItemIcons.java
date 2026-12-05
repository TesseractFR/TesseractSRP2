package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.srp.common.adapter.userside.display.QualityDisplay;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems;
import onl.tesseract.srp.contract.adapter.userside.display.ContractScrollDisplay;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import onl.tesseract.srp.contract.domain.port.userside.ContractScrollService;
import onl.tesseract.srp.customitem.domain.model.CustomMaterial;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
import onl.tesseract.srp.market.adapter.serverside.contract.ContractIdMapper;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MenuLore;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Noms et icônes des objets de l'hôtel des ventes. L'apparence d'un item custom vient du module customItem ;
 * un matériau retiré de sa configuration depuis la mise en vente s'affiche avec une icône neutre et son identifiant.
 * Un parchemin s'affiche comme dans l'inventaire, par {@link ContractScrollDisplay} du module contrat.
 */
@org.springframework.stereotype.Component
public class AuctionItemIcons {
    /** Nom d'un parchemin dont le contrat vient de disparaître, entre deux purges des annonces. */
    private static final String UNKNOWN_SCROLL_NAME = "Contrat";
    private static final String QUOTE_BAR = "┃ ";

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

    /** @return le nom de l'objet, pour le tri : « Titane », ou « Contrat · Wheat » comme sur le parchemin */
    public String getItemName(AuctionItem item) {
        return switch (item) {
            case CustomItemLot(MaterialName material, _, _) -> getDisplayName(material);
            case ContractScroll(ContractId contractId) -> findContract(contractId)
                    .map(ContractScrollDisplay::createTitle)
                    .orElse(UNKNOWN_SCROLL_NAME);
        };
    }

    /**
     * @return les noms où chercher le texte saisi : celui de l'objet, et pour un parchemin le nom affiché du matériau
     * que son contrat demande, pour qu'il apparaisse avec les lots de cet item
     */
    public List<String> findSearchableNames(AuctionItem item) {
        return switch (item) {
            case CustomItemLot lot -> List.of(getItemName(lot));
            case ContractScroll(ContractId contractId) -> findContract(contractId)
                    .map(contract -> List.of(ContractScrollDisplay.createTitle(contract), getDisplayName(contract.material())))
                    .orElse(List.of(UNKNOWN_SCROLL_NAME));
        };
    }

    /** @return la qualité de l'objet pour le filtre : celle du lot, ou la qualité minimale que demande le contrat */
    public Optional<Quality> findQuality(AuctionItem item) {
        return switch (item) {
            case CustomItemLot(_, Quality quality, _) -> Optional.of(quality);
            case ContractScroll(ContractId contractId) -> findContract(contractId).map(Contract::minimalQuality);
        };
    }

    public Component formatQuality(Quality quality) {
        QualityDisplay display = QualityDisplay.from(quality);
        return Component.text(display.label(), display.color());
    }

    /** @return par exemple « Titane (Bonne) » */
    public Component formatMaterial(MaterialName material, Quality quality) {
        return Component.text(getDisplayName(material) + " (", NamedTextColor.WHITE)
                .append(formatQuality(quality))
                .append(Component.text(")", NamedTextColor.WHITE));
    }

    /** @return par exemple « 16 × Titane (Bonne) », ou « Contrat · Wheat » */
    public Component formatItem(AuctionItem item) {
        return switch (item) {
            case CustomItemLot(MaterialName lotMaterial, Quality lotQuality, ItemQuantity lotQuantity) -> Component.text(lotQuantity.value() + " × ", NamedTextColor.WHITE)
                    .append(formatMaterial(lotMaterial, lotQuality));
            case ContractScroll scroll -> Component.text(getItemName(scroll), NamedTextColor.WHITE);
        };
    }

    /** @return l'icône d'un objet de l'hôtel des ventes : ce qu'il est, puis {@code lore} */
    public ItemStack createIcon(AuctionItem item, List<Component> lore) {
        return switch (item) {
            case CustomItemLot(MaterialName lotMaterial, Quality lotQuality, ItemQuantity lotQuantity) -> {
                ItemStack base = getBaseItem(lotMaterial);
                base.setAmount(Math.min(lotQuantity.value(), base.getMaxStackSize()));
                List<Component> lines = new ArrayList<>();
                lines.add(MenuLore.value("Qualité", formatQuality(lotQuality)));
                lines.add(MenuLore.value("Quantité", String.valueOf(lotQuantity.value()), NamedTextColor.WHITE));
                lines.addAll(lore);
                yield MarketMenuIcons.createIcon(base, MenuLore.name(getDisplayName(lotMaterial)), lines);
            }
            case ContractScroll(ContractId contractId) -> {
                Optional<Contract> contract = findContract(contractId);
                List<Component> lines = new ArrayList<>();
                contract.ifPresent(foundContract ->
                        ContractScrollDisplay.createLore(foundContract).get().stream().map(AuctionItemIcons::quote).forEach(lines::add));
                lines.addAll(lore);
                Component name = contract.map(ContractScrollDisplay::createName).orElse(MenuLore.name(UNKNOWN_SCROLL_NAME));
                yield MarketMenuIcons.createIcon(ContractScrollItems.BASE_SCROLL, name, lines);
            }
        };
    }

    /**
     * Le contenu du contrat est cité, en italique derrière une barre, pour que les lignes de la vente (prix, vendeur,
     * action) ressortent en dessous.
     */
    private static Component quote(Component contractLine) {
        return Component.text(QUOTE_BAR, NamedTextColor.DARK_GRAY).append(contractLine.decoration(TextDecoration.ITALIC, true));
    }

    private Optional<Contract> findContract(ContractId contractId) {
        return contractScrollService.findValidContract(ContractIdMapper.toContractModule(contractId));
    }

    private ItemStack getBaseItem(MaterialName material) {
        return Optional.ofNullable(customItemService.getItemStack(material))
                .map(ItemStack::clone)
                .orElseGet(() -> new ItemStack(Material.PAPER));
    }
}
