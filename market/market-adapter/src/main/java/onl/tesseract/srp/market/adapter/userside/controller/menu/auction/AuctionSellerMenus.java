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
import xyz.xenondevs.invui.item.Item;

import java.util.List;
import java.util.Map;

import static net.kyori.adventure.text.Component.text;
import static onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons.createIcon;
import static onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuLayout.createButton;

/** Le côté vendeur de l'hôtel des ventes : la mise en vente, avec le bouton qui y mène depuis la fenêtre de l'hôtel des ventes. */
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

    /**
     * @param quota annonces du joueur sur sa limite, affichées sur le bouton
     * @param back  rouvre l'hôtel des ventes depuis le menu ouvert
     * @return le bouton « Vendre un item » ({@code s})
     */
    public Map<Character, Item> createButtons(Player player, ListingQuota quota, Runnable back) {
        return Map.of(
                's', createButton(createIcon(new ItemStack(Material.EMERALD), Component.text("Vendre un item", NamedTextColor.GOLD), createSellLore(quota)),
                        clicker -> openSellSelection(clicker, back)));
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
