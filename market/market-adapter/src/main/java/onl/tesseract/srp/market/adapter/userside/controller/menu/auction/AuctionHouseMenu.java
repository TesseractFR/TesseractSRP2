package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.display.QualityDisplay;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenu;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenuEntry;
import onl.tesseract.srp.common.adapter.userside.menu.TexturedMenuTitle;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.AuctionSearchDialog;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ConfirmationDialog;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.DialogLayout;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.AuctionPurchase;
import onl.tesseract.srp.market.domain.model.auction.ListingQuota;
import onl.tesseract.srp.market.domain.model.exception.MarketException;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionBrowsingService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionPurchaseService;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static net.kyori.adventure.text.Component.text;

/**
 * Hôtel des ventes : les annonces en cours, de la plus récente à la plus ancienne par défaut. La ligne de boutons
 * ouvre la recherche, change le tri et la qualité affichée, et mène à la mise en vente ({@link AuctionSellerMenus}).
 * La recherche, le tri et la qualité sont gardés tant que le joueur revient à ce menu.
 */
public class AuctionHouseMenu extends PagedMenu {
    private static final String TEXTURE_ID = "tesseract:auction_house_menu";
    /** Le titre d'un coffre commence à 8 pixels du bord gauche du menu. */
    private static final int TEXTURE_OFFSET = -8;
    private static final int INFORMATION_COLUMN = 2;
    private static final int SEARCH_COLUMN = 3;
    private static final int SORT_COLUMN = 4;
    private static final int QUALITY_COLUMN = 5;
    private static final int SELL_COLUMN = 6;

    private final AuctionBrowsingService auctionBrowsingService;
    private final AuctionPurchaseService auctionPurchaseService;
    private final AuctionListingService auctionListingService;
    private final AuctionItemIcons auctionItemIcons;
    private final MarketMessageFormatter marketMessageFormatter;
    private final Clock marketClock;
    private final AuctionSellerMenus auctionSellerMenus;

    private final AuctionSearch search = new AuctionSearch();
    private Map<AuctionListing, DisplayedListing> displayedListings = Map.of();
    private ListingQuota quota;

    public AuctionHouseMenu(AuctionBrowsingService auctionBrowsingService, AuctionPurchaseService auctionPurchaseService,
                            AuctionListingService auctionListingService, AuctionItemIcons auctionItemIcons,
                            MarketMessageFormatter marketMessageFormatter, Clock marketClock, AuctionSellerMenus auctionSellerMenus) {
        super(TexturedMenuTitle.create(TEXTURE_ID, "", 0, TEXTURE_OFFSET), null);
        this.auctionBrowsingService = auctionBrowsingService;
        this.auctionPurchaseService = auctionPurchaseService;
        this.auctionListingService = auctionListingService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
        this.marketClock = marketClock;
        this.auctionSellerMenus = auctionSellerMenus;
    }

    /**
     * Lit les annonces et le quota du joueur, puis ouvre le menu. Tout ce qui vient de la base est lu ici, et pas à
     * chaque changement de tri ou de qualité.
     */
    @Override
    public void open(Player viewer) {
        Map<PlayerId, String> sellerNames = new HashMap<>();
        Map<AuctionListing, DisplayedListing> listings = new LinkedHashMap<>();
        for (AuctionListing listing : auctionBrowsingService.findOngoingListings()) {
            String sellerName = sellerNames.computeIfAbsent(listing.seller(), AuctionHouseMenu::getPlayerName);
            listings.put(listing, createDisplayedListing(viewer, listing, sellerName));
        }
        displayedListings = listings;
        quota = auctionListingService.getQuota(new PlayerId(viewer.getUniqueId()));
        super.open(viewer);
    }

    @Override
    protected List<PagedMenuEntry> createEntries(Player viewer) {
        return search.apply(displayedListings.keySet(),
                        listing -> displayedListings.get(listing).view().sortName(),
                        listing -> displayedListings.get(listing).searchableTexts(),
                        listing -> displayedListings.get(listing).view().qualities())
                .stream()
                .map(listing -> displayedListings.get(listing).entry())
                .toList();
    }

    @Override
    protected void placeButtonRow(Player viewer) {
        addButton(buttonSlot(INFORMATION_COLUMN), createInformationIcon());
        addButton(buttonSlot(SEARCH_COLUMN), createSearchIcon(), click -> {
            if (click.isRightClick()) {
                search.clearText();
                refresh(viewer);
            } else {
                openSearch(viewer);
            }
        });
        addButton(buttonSlot(SORT_COLUMN), createSortIcon(), () -> {
            search.selectNextSort();
            refresh(viewer);
        });
        addButton(buttonSlot(QUALITY_COLUMN), createQualityIcon(), () -> {
            search.selectNextQuality();
            refresh(viewer);
        });
        addButton(buttonSlot(SELL_COLUMN), auctionSellerMenus.createSellIcon(quota),
                () -> auctionSellerMenus.openSellSelection(viewer, () -> open(viewer)));
    }

    private void openSearch(Player viewer) {
        viewer.showDialog(AuctionSearchDialog.build(search.getText(),
                text -> {
                    search.changeText(text);
                    open(viewer);
                },
                () -> open(viewer)));
    }

    private static String getPlayerName(PlayerId player) {
        return Optional.ofNullable(Bukkit.getOfflinePlayer(player.value()).getName()).orElse("?");
    }

    private DisplayedListing createDisplayedListing(Player viewer, AuctionListing listing, String sellerName) {
        AuctionItemView view = auctionItemIcons.view(listing.item());
        List<String> searchableTexts = new ArrayList<>(view.searchableNames());
        searchableTexts.add(sellerName);
        return new DisplayedListing(view, searchableTexts, createListingEntry(viewer, listing, view, sellerName));
    }

    private PagedMenuEntry createListingEntry(Player viewer, AuctionListing listing, AuctionItemView view, String sellerName) {
        Instant now = marketClock.instant();
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .newline()
                .append(text("Annonce", NamedTextColor.GOLD))
                .newline()
                .addField(text("Prix"), marketMessageFormatter.formatPrice(listing.price()))
                .addField(text("Vendeur"), text(sellerName, NamedTextColor.WHITE))
                .addField(text("Expire dans"),
                        text(marketMessageFormatter.formatRemainingTime(listing.expiresAt(), now), NamedTextColor.WHITE))
                .newline();
        if (listing.seller().value().equals(viewer.getUniqueId())) {
            lore.append(text("C'est ton annonce", NamedTextColor.GRAY));
            return new PagedMenuEntry(auctionItemIcons.createIcon(view, lore.get()), () -> { });
        }
        lore.action().append(text("Clique pour acheter", NamedTextColor.YELLOW)).newline();
        return new PagedMenuEntry(auctionItemIcons.createIcon(view, lore.get()), () -> confirmPurchase(viewer, listing, view, sellerName));
    }

    private void confirmPurchase(Player viewer, AuctionListing listing, AuctionItemView view, String sellerName) {
        viewer.showDialog(ConfirmationDialog.build(DialogLayout.title("Confirmer l'achat", NamedTextColor.GOLD),
                DialogLayout.body(auctionItemIcons.createIcon(view, List.of()), auctionItemIcons.formatItem(listing.item()),
                        DialogLayout.labeled("Vendeur", DialogLayout.value(sellerName)),
                        DialogLayout.labeled("Prix", marketMessageFormatter.formatPrice(listing.price()))),
                "Acheter",
                () -> buy(viewer, listing),
                () -> open(viewer)));
    }

    private void buy(Player viewer, AuctionListing listing) {
        try {
            AuctionPurchase purchase = auctionPurchaseService.buy(new PlayerId(viewer.getUniqueId()), listing.id());
            viewer.sendMessage(marketMessageFormatter.formatAuctionPurchase(auctionItemIcons.formatItem(listing.item()), purchase));
        } catch (MarketException refusal) {
            viewer.sendMessage(marketMessageFormatter.formatAuctionRefusal(refusal));
        }
        open(viewer);
    }

    private ItemStack createInformationIcon() {
        return MarketMenuIcons.createInformationIcon(new ItemLoreBuilder()
                .bullet().append(text("Les joueurs y vendent leurs items custom et leurs parchemins de contrat, à prix fixe,"
                        + " pour quelques jours", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Cherche un item ou un vendeur avec la boussole", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Trie et filtre par qualité avec les boutons du bas", NamedTextColor.GRAY)).newline()
                .newline()
                .append(text("Vendre", NamedTextColor.GOLD))
                .newline()
                .bullet().append(text("Ton grade limite tes annonces en même temps", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Un dépôt par stack, payé à la mise en vente et jamais rendu", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Une taxe est retenue sur le prix à la vente", NamedTextColor.GRAY)).newline()
                .addField(text("Tes annonces"), marketMessageFormatter.formatListingQuota(quota))
                .newline()
                .addField(text("Annonces en cours"), text(displayedListings.size(), NamedTextColor.WHITE))
                .get());
    }

    private ItemStack createSearchIcon() {
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .append(text("Cherche dans le nom des items et des vendeurs", NamedTextColor.GRAY))
                .newline(2);
        if (!search.getText().isBlank()) {
            lore.addField(text("Recherche"), text(search.getText(), NamedTextColor.WHITE))
                    .addField(text("Annonces trouvées"), text(getEntryCount(), NamedTextColor.WHITE))
                    .newline();
        }
        lore.action().append(text("Clique pour rechercher", NamedTextColor.YELLOW)).newline();
        if (!search.getText().isBlank()) {
            lore.action().append(text("Clic droit pour effacer la recherche", NamedTextColor.YELLOW)).newline();
        }
        return MarketMenuIcons.createIcon(new ItemStack(Material.COMPASS), Component.text("Rechercher", NamedTextColor.GOLD), lore.get());
    }

    private ItemStack createSortIcon() {
        ItemLoreBuilder lore = new ItemLoreBuilder();
        for (AuctionSort sort : AuctionSort.values()) {
            addChoice(lore, sort.getLabel(), sort == search.getSort());
        }
        lore.newline().action().append(text("Clique pour changer de tri", NamedTextColor.YELLOW)).newline();
        return MarketMenuIcons.createIcon(new ItemStack(Material.HOPPER), Component.text("Trier", NamedTextColor.GOLD), lore.get());
    }

    private ItemStack createQualityIcon() {
        ItemLoreBuilder lore = new ItemLoreBuilder();
        Optional<Quality> shownQuality = search.findQuality();
        addChoice(lore, "Toutes", shownQuality.isEmpty());
        for (Quality quality : Quality.values()) {
            addChoice(lore, QualityDisplay.from(quality).label(), shownQuality.equals(Optional.of(quality)));
        }
        lore.newline().action().append(text("Clique pour changer de qualité", NamedTextColor.YELLOW)).newline();
        return MarketMenuIcons.createIcon(new ItemStack(Material.AMETHYST_SHARD), Component.text("Qualité", NamedTextColor.GOLD), lore.get());
    }

    /** Ajoute un choix du tri ou du filtre : le choix actif derrière une flèche, les autres à puce. */
    private static void addChoice(ItemLoreBuilder lore, String choice, boolean selected) {
        if (selected) {
            lore.action().append(text(choice, NamedTextColor.YELLOW)).newline();
        } else {
            lore.bullet().append(text(choice, NamedTextColor.GRAY)).newline();
        }
    }

    /**
     * Annonce prête à afficher.
     *
     * @param searchableTexts textes où chercher : noms de l'objet et nom du vendeur
     */
    private record DisplayedListing(AuctionItemView view, List<String> searchableTexts, PagedMenuEntry entry) {
    }
}
