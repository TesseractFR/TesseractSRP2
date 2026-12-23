package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.display.QualityDisplay;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.customitem.domain.model.CustomMaterial;
import onl.tesseract.srp.customitem.domain.port.userside.CustomItemService;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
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
 */
@org.springframework.stereotype.Component
public class AuctionItemIcons {
    private final CustomItemService customItemService;

    public AuctionItemIcons(CustomItemService customItemService) {
        this.customItemService = customItemService;
    }

    /** @return le nom du matériau custom, tel que configuré dans le module customItem */
    public String getDisplayName(MaterialName material) {
        return Optional.ofNullable(customItemService.getCustomMaterial(material))
                .map(CustomMaterial::displayName)
                .map(MaterialName::value)
                .orElse(material.value());
    }

    /** @return par exemple « Titane (Bonne) » */
    public Component formatMaterial(MaterialName material, Quality quality) {
        return text(getDisplayName(material) + " (", NamedTextColor.WHITE)
                .append(formatQuality(quality))
                .append(text(")", NamedTextColor.WHITE));
    }

    /** @return par exemple « 16 × Titane (Bonne) » */
    public Component formatLot(CustomItemLot lot) {
        return text(lot.quantity().value() + " × ", NamedTextColor.WHITE).append(formatMaterial(lot.material(), lot.quality()));
    }

    /** @return l'icône d'un lot : sa qualité et sa quantité, puis {@code lore} */
    public ItemStack createIcon(CustomItemLot lot, List<Component> lore) {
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

    private static Component formatQuality(Quality quality) {
        QualityDisplay display = QualityDisplay.from(quality);
        return text(display.label(), display.color());
    }
}
