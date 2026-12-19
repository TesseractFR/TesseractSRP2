package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.auction.ListingQuota;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingWithdrawalService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionTaxService;
import onl.tesseract.srp.market.domain.port.userside.auction.RetrievalBoxService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import xyz.xenondevs.invui.item.Item;

import java.time.Clock;
import java.util.List;
import java.util.Map;

import static net.kyori.adventure.text.Component.text;
import static onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons.createIcon;
import static onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuLayout.createButton;

/**
 * Le côté vendeur de l'hôtel des ventes : ses annonces, la mise en vente et la boîte de retrait, avec les boutons qui
 * y mènent depuis la fenêtre de l'hôtel des ventes.
 */
@org.springframework.stereotype.Component
public class AuctionSellerMenus {
    private final AuctionListingService auctionListingService;
    private final AuctionTaxService auctionTaxService;
    private final AuctionListingWithdrawalService auctionListingWithdrawalService;
    private final RetrievalBoxService retrievalBoxService;
    private final AuctionItemIcons auctionItemIcons;
    private final MarketMessageFormatter marketMessageFormatter;
    private final Clock marketClock;

    public AuctionSellerMenus(AuctionListingService auctionListingService, AuctionTaxService auctionTaxService,
                              AuctionListingWithdrawalService auctionListingWithdrawalService, RetrievalBoxService retrievalBoxService,
                              AuctionItemIcons auctionItemIcons, MarketMessageFormatter marketMessageFormatter, Clock marketClock) {
        this.auctionListingService = auctionListingService;
        this.auctionTaxService = auctionTaxService;
        this.auctionListingWithdrawalService = auctionListingWithdrawalService;
        this.retrievalBoxService = retrievalBoxService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
        this.marketClock = marketClock;
    }

    /**
     * @param quota annonces du joueur sur sa limite, affichées sur les boutons
     * @param back  rouvre l'hôtel des ventes depuis les menus ouverts
     * @return les boutons « Mes annonces » ({@code m}), « Vendre un item » ({@code s}) et la boîte de retrait ({@code b})
     */
    public Map<Character, Item> createButtons(Player player, ListingQuota quota, Runnable back) {
        int retrievalItemCount = retrievalBoxService.findItemsByOwner(new PlayerId(player.getUniqueId())).size();
        return Map.of(
                'm', createButton(createIcon(new ItemStack(Material.WRITABLE_BOOK), Component.text("Mes annonces", NamedTextColor.GOLD),
                                new ItemLoreBuilder()
                                        .append(text("Tes annonces en cours et le temps qu'il leur reste", NamedTextColor.GRAY))
                                        .newline(2)
                                        .addField(text("Annonces"), marketMessageFormatter.formatListingQuota(quota))
                                        .newline()
                                        .action().append(text("Clique pour ouvrir", NamedTextColor.YELLOW)).newline()
                                        .get()),
                        clicker -> openListings(clicker, back)),
                's', createButton(createIcon(new ItemStack(Material.EMERALD), Component.text("Vendre un item", NamedTextColor.GOLD), createSellLore(quota)),
                        clicker -> openSellSelection(clicker, back)),
                'b', createButton(createIcon(new ItemStack(Material.CHEST), Component.text("Boîte de retrait", NamedTextColor.GOLD),
                                new ItemLoreBuilder()
                                        .append(text("Invendus, annonces retirées et achats en attente", NamedTextColor.GRAY))
                                        .newline(2)
                                        .addField(text("À récupérer"),
                                                text(retrievalItemCount,
                                                        retrievalItemCount > 0 ? NamedTextColor.GREEN : NamedTextColor.WHITE))
                                        .newline()
                                        .action().append(text("Clique pour ouvrir", NamedTextColor.YELLOW)).newline()
                                        .get()),
                        clicker -> openRetrievalBox(clicker, back)));
    }

    /** Ouvre les annonces du joueur ; {@code back} rouvre le menu précédent. */
    public void openListings(Player player, Runnable back) {
        new AuctionListingsMenu(auctionListingService, auctionListingWithdrawalService, auctionItemIcons, marketMessageFormatter,
                marketClock, back).open(player);
    }

    /** Ouvre le choix de l'item à vendre ; une mise en vente faite mène aux annonces du joueur. */
    public void openSellSelection(Player player, Runnable back) {
        new AuctionSellMenu(auctionListingService, auctionTaxService, auctionItemIcons, marketMessageFormatter, back,
                viewer -> openListings(viewer, back)).open(player);
    }

    /** Ouvre la boîte de retrait du joueur. */
    public void openRetrievalBox(Player player, Runnable back) {
        new RetrievalBoxMenu(retrievalBoxService, auctionItemIcons, marketMessageFormatter, back).open(player);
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
