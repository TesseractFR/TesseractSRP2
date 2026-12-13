package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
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
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import static net.kyori.adventure.text.Component.text;

/**
 * Noms et icônes des objets de l'hôtel des ventes. L'apparence d'un item custom vient du module customItem ;
 * un matériau retiré de sa configuration depuis la mise en vente s'affiche avec une icône neutre et son identifiant.
 * Un parchemin s'affiche comme dans l'inventaire, par {@link ContractScrollDisplay} du module contrat.
 */
@org.springframework.stereotype.Component
public class AuctionItemIcons {
    /** Nom d'un parchemin dont le contrat vient de disparaître, entre deux purges des annonces. */
    private static final String UNKNOWN_SCROLL_NAME = "Contrat";
    /** Langue des parchemins affichés : les menus du marché ne sont pas encore traduits, ils sont en français. */
    private static final Locale SCROLL_LOCALE = Locale.FRENCH;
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

    /**
     * Lit une seule fois ce que les menus montrent de l'objet : pour un parchemin, son contrat est cherché en base.
     *
     * @return le nom, les noms de recherche, la qualité et l'icône de l'objet
     */
    public AuctionItemView view(AuctionItem item) {
        return switch (item) {
            case CustomItemLot lot -> viewLot(lot);
            case ContractScroll(ContractId contractId) -> findContract(contractId)
                    .map(this::viewScroll)
                    .orElseGet(AuctionItemIcons::viewUnknownScroll);
        };
    }

    private Component formatQuality(Quality quality) {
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
            case ContractScroll scroll -> Component.text(view(scroll).sortName(), NamedTextColor.WHITE);
        };
    }

    /** @return l'icône d'un objet de l'hôtel des ventes : ce qu'il est, puis {@code lore} */
    public ItemStack createIcon(AuctionItem item, List<Component> lore) {
        return createIcon(view(item), lore);
    }

    /** @return l'icône d'un objet déjà lu par {@link #view(AuctionItem)} : ce qu'il est, puis {@code lore} */
    public ItemStack createIcon(AuctionItemView view, List<Component> lore) {
        List<Component> lines = new ArrayList<>(view.description());
        lines.addAll(lore);
        return MarketMenuIcons.createIcon(view.baseIcon(), view.title(), lines);
    }

    private AuctionItemView viewLot(CustomItemLot lot) {
        String name = getDisplayName(lot.material());
        ItemStack base = getBaseItem(lot.material());
        base.setAmount(Math.min(lot.quantity().value(), base.getMaxStackSize()));
        return new AuctionItemView(Component.text(name, NamedTextColor.GOLD), name, List.of(name), Set.of(lot.quality()), base,
                new ItemLoreBuilder()
                        .addField(text("Qualité"), formatQuality(lot.quality()))
                        .addField(text("Quantité"), text(lot.quantity().value(), NamedTextColor.WHITE))
                        .get());
    }

    private AuctionItemView viewScroll(Contract contract) {
        Component name = ContractScrollDisplay.createName(contract, SCROLL_LOCALE);
        String title = PlainTextComponentSerializer.plainText().serialize(name);
        return new AuctionItemView(name, title,
                List.of(title, getDisplayName(contract.material())), Set.of(contract.minimalQuality()), ContractScrollItems.BASE_SCROLL,
                ContractScrollDisplay.createLore(contract, SCROLL_LOCALE).get().stream().map(AuctionItemIcons::quote).toList());
    }

    /** Un parchemin dont le contrat vient de disparaître, entre deux purges des annonces. */
    private static AuctionItemView viewUnknownScroll() {
        return new AuctionItemView(Component.text(UNKNOWN_SCROLL_NAME, NamedTextColor.GOLD), UNKNOWN_SCROLL_NAME, List.of(UNKNOWN_SCROLL_NAME), Set.of(),
                ContractScrollItems.BASE_SCROLL, List.of());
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
