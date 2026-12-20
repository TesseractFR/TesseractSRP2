package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.auction.ListingQuota;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionTaxService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

import static net.kyori.adventure.text.Component.text;
import static onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons.createIcon;

/** Le côté vendeur de l'hôtel des ventes : la mise en vente, avec l'icône du bouton qui y mène depuis l'hôtel des ventes. */
@org.springframework.stereotype.Component
public class AuctionSellerMenus {
    private final AuctionListingService auctionListingService;
    private final AuctionTaxService auctionTaxService;
    private final AuctionItemIcons auctionItemIcons;
    private final MarketMessageFormatter marketMessageFormatter;

    public AuctionSellerMenus(AuctionListingService auctionListingService, AuctionTaxService auctionTaxService,
                              AuctionItemIcons auctionItemIcons, MarketMessageFormatter marketMessageFormatter) {
        this.auctionListingService = auctionListingService;
        this.auctionTaxService = auctionTaxService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    /** @return l'icône du bouton « Vendre un item », avec les annonces du joueur sur sa limite */
    public ItemStack createSellIcon(ListingQuota quota) {
        return createIcon(new ItemStack(Material.EMERALD), Component.text("Vendre un item", NamedTextColor.GOLD), createSellLore(quota));
    }

    /** Ouvre le choix de l'item à vendre ; une mise en vente faite rouvre l'hôtel des ventes. */
    public void openSellSelection(Player player, Runnable back) {
        new AuctionSellMenu(auctionListingService, auctionTaxService, auctionItemIcons, marketMessageFormatter, back,
                viewer -> back.run()).open(player);
    }

    private List<Component> createSellLore(ListingQuota quota) {
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .append(text("Mets en vente un item custom ou un parchemin de contrat de ton inventaire", NamedTextColor.GRAY))
                .newline(2)
                .addField(text("Annonces"), marketMessageFormatter.formatListingQuota(quota))
                .newline();
        if (quota.isReached()) {
            lore.append(text("Limite de ton grade atteinte", NamedTextColor.RED));
        } else {
            lore.action().append(text("Clique pour choisir l'item", NamedTextColor.YELLOW)).newline();
        }
        return lore.get();
    }
}
