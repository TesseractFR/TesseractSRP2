package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ConfirmationDialog;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.DialogLayout;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MenuLore;
import onl.tesseract.srp.market.adapter.userside.controller.menu.TexturedTitle;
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
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.gui.PagedGui;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemBuilder;
import xyz.xenondevs.invui.item.ItemWrapper;
import xyz.xenondevs.invui.window.AnvilWindow;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import static onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons.createIcon;
import static onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuLayout.createButton;
import static onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuLayout.createInformationButton;
import static onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuLayout.createPagedGui;

/**
 * Hôtel des ventes, dans une fenêtre d'enclume : le champ de texte filtre les annonces à chaque lettre, sur le nom
 * de l'objet ou du vendeur. Les cases du haut changent le tri et la qualité affichée ; l'emplacement de l'inventaire
 * montre les annonces, et sa dernière ligne mène aux annonces du joueur, à la mise en vente et à la boîte de retrait
 * ({@link AuctionSellerMenus}).
 * Par défaut, les annonces vont de la plus récente à la plus ancienne.
 */
@org.springframework.stereotype.Component
public class AuctionHouseMenu {
    private static final String TEXTURE_ID = "tesseract:auction_house_menu";
    /** Le titre d'une enclume commence à 60 pixels du bord gauche de la fenêtre. */
    private static final int TEXTURE_OFFSET = -60;
    /** Trois lignes d'annonces, puis la ligne de boutons à la place de la barre rapide. */
    private static final int CONTENT_ROWS = 3;

    private final AuctionBrowsingService auctionBrowsingService;
    private final AuctionPurchaseService auctionPurchaseService;
    private final AuctionListingService auctionListingService;
    private final AuctionItemIcons auctionItemIcons;
    private final MarketMessageFormatter marketMessageFormatter;
    private final Clock marketClock;
    private final AuctionSellerMenus auctionSellerMenus;

    public AuctionHouseMenu(AuctionBrowsingService auctionBrowsingService, AuctionPurchaseService auctionPurchaseService,
                            AuctionListingService auctionListingService, AuctionItemIcons auctionItemIcons,
                            MarketMessageFormatter marketMessageFormatter, Clock marketClock, AuctionSellerMenus auctionSellerMenus) {
        this.auctionBrowsingService = auctionBrowsingService;
        this.auctionPurchaseService = auctionPurchaseService;
        this.auctionListingService = auctionListingService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
        this.marketClock = marketClock;
        this.auctionSellerMenus = auctionSellerMenus;
    }

    /** Ouvre l'hôtel des ventes sur une recherche vide. */
    public void open(Player player) {
        open(player, new AuctionSearch());
    }

    /** Ouvre l'hôtel des ventes en reprenant la recherche, le tri et la qualité de {@code search}. */
    private void open(Player player, AuctionSearch search) {
        List<AuctionListing> listings = auctionBrowsingService.findOngoingListings();
        Map<UUID, String> sellerNames = new HashMap<>();
        Function<AuctionListing, String> sellerName = listing -> sellerNames.computeIfAbsent(listing.seller().value(),
                seller -> Optional.ofNullable(Bukkit.getOfflinePlayer(seller).getName()).orElse("?"));
        // Le contrat d'un parchemin se lit en base : une fois par annonce à l'ouverture, avec son icône, et pas à chaque
        // lettre tapée ni à chaque comparaison du tri.
        Map<AuctionListing, AuctionItemView> views = new HashMap<>();
        Map<AuctionListing, List<String>> searchableTexts = new HashMap<>();
        Map<AuctionListing, Item> listingItems = new HashMap<>();
        for (AuctionListing listing : listings) {
            AuctionItemView view = auctionItemIcons.view(listing.item());
            views.put(listing, view);
            List<String> texts = new ArrayList<>(view.searchableNames());
            texts.add(sellerName.apply(listing));
            searchableTexts.put(listing, texts);
            listingItems.put(listing, createListingItem(listing, view, sellerName.apply(listing), search));
        }
        PlayerId playerId = new PlayerId(player.getUniqueId());
        ListingQuota quota = auctionListingService.getQuota(playerId);

        PagedGui<Item> results = createPagedGui(CONTENT_ROWS, "< i . m s b . c >", createBottomButtons(player, search, listings.size(), quota), List.of());
        Runnable refresh = () -> results.setContent(search.apply(listings, listing -> views.get(listing).sortName(), searchableTexts::get,
                        listing -> views.get(listing).qualities())
                .stream()
                .map(listingItems::get)
                .toList());
        refresh.run();

        Gui searchBar = Gui.builder()
                .setStructure("e t q")
                .addIngredient('e', Item.builder()
                        .setItemProvider(viewer -> new ItemWrapper(createSearchInput(search)))
                        .updateOnClick()
                        .build())
                .addIngredient('t', Item.builder()
                        .setItemProvider(viewer -> new ItemWrapper(createSortIcon(search)))
                        .addClickHandler(click -> {
                            search.selectNextSort();
                            refresh.run();
                        })
                        .updateOnClick()
                        .build())
                .addIngredient('q', Item.builder()
                        .setItemProvider(viewer -> new ItemWrapper(createQualityIcon(search)))
                        .addClickHandler(click -> {
                            search.selectNextQuality();
                            refresh.run();
                        })
                        .updateOnClick()
                        .build())
                .build();

        AnvilWindow.builder()
                .setUpperGui(searchBar)
                .setLowerGui(results)
                .setTitle(TexturedTitle.create(TEXTURE_ID, TEXTURE_OFFSET, Component.text("Hôtel des ventes")))
                .setResultAlwaysValid(true)
                .addRenameHandler(text -> {
                    search.changeText(text);
                    refresh.run();
                })
                .open(player);
    }

    private Map<Character, Item> createBottomButtons(Player player, AuctionSearch search, int listingCount, ListingQuota quota) {
        Map<Character, Item> buttons = new HashMap<>(auctionSellerMenus.createButtons(player, quota, () -> open(player, search)));
        buttons.putAll(Map.of(
                'i', createInformationButton(List.of(
                        MenuLore.bullet("Les joueurs y vendent leurs items custom"),
                        MenuLore.bullet("et leurs parchemins de contrat"),
                        MenuLore.bullet("à prix fixe, pour quelques jours"),
                        MenuLore.bullet("Cherche un item ou un vendeur dans la barre"),
                        MenuLore.bullet("Trie et filtre par qualité avec les cases du haut"),
                        Component.empty(),
                        MenuLore.section("Vendre"),
                        MenuLore.bullet("Une taxe progressive est prise sur le prix"),
                        MenuLore.bullet("Un invendu revient dans ta boîte de retrait"),
                        MenuLore.bullet("Ton grade limite tes annonces en même temps"),
                        MenuLore.value("Tes annonces", marketMessageFormatter.formatListingQuota(quota)),
                        Component.empty(),
                        MenuLore.value("Annonces en cours", String.valueOf(listingCount), NamedTextColor.WHITE))),
                'c', createButton(createIcon(new ItemStack(Material.BARRIER), MenuLore.name("Effacer la recherche"), List.of(
                                MenuLore.text("Vide la barre de recherche"),
                                Component.empty(),
                                MenuLore.action("Clique pour effacer"))),
                        clicker -> {
                            search.clearText();
                            open(clicker, search);
                        })));
        return buttons;
    }

    /**
     * Objet invisible de la première case : le client remplit la barre de recherche avec son nom, ce qui garde
     * le texte saisi quand la fenêtre se rouvre.
     */
    private static ItemStack createSearchInput(AuctionSearch search) {
        return new ItemBuilder(Material.BARRIER)
                .setName(Component.text(search.getText()))
                .hideTooltip(true)
                .set(DataComponentTypes.ITEM_MODEL, Key.key("air"))
                .get();
    }

    private static ItemStack createSortIcon(AuctionSearch search) {
        List<Component> lore = new ArrayList<>();
        for (AuctionSort sort : AuctionSort.values()) {
            lore.add(sort == search.getSort()
                    ? MenuLore.action(sort.getLabel()).color(NamedTextColor.WHITE)
                    : MenuLore.bullet(sort.getLabel()));
        }
        lore.add(Component.empty());
        lore.add(MenuLore.action("Clique pour changer de tri"));
        return createIcon(new ItemStack(Material.HOPPER), MenuLore.name("Trier"), lore);
    }

    private ItemStack createQualityIcon(AuctionSearch search) {
        List<Component> lore = new ArrayList<>();
        lore.add(search.isAllQualities()
                ? MenuLore.action("Toutes").color(NamedTextColor.WHITE)
                : MenuLore.bullet("Toutes"));
        for (Quality quality : Quality.values()) {
            boolean selected = !search.isAllQualities() && search.getQuality() == quality;
            lore.add((selected ? MenuLore.action("") : MenuLore.bullet("")).append(auctionItemIcons.formatQuality(quality)));
        }
        lore.add(Component.empty());
        lore.add(MenuLore.action("Clique pour changer de qualité"));
        return createIcon(new ItemStack(Material.AMETHYST_SHARD), MenuLore.name("Qualité"), lore);
    }

    private Item createListingItem(AuctionListing listing, AuctionItemView view, String sellerName, AuctionSearch search) {
        Instant now = marketClock.instant();
        ItemStack icon = auctionItemIcons.createIcon(view, List.of(
                Component.empty(),
                MenuLore.section("Annonce"),
                MenuLore.value("Prix", marketMessageFormatter.formatPrice(listing.price())),
                MenuLore.value("Vendeur", sellerName, NamedTextColor.WHITE),
                MenuLore.value("Expire dans", marketMessageFormatter.formatRemainingTime(listing.expiresAt(), now), NamedTextColor.WHITE),
                Component.empty(),
                MenuLore.action("Clique pour acheter")));
        return createButton(icon, clicker -> clicker.showDialog(ConfirmationDialog.build(DialogLayout.title("Confirmer l'achat", NamedTextColor.GOLD),
                DialogLayout.header(auctionItemIcons.createIcon(view, List.of()), auctionItemIcons.formatItem(listing.item())),
                List.of(DialogLayout.labeled("Vendeur", DialogLayout.value(sellerName)),
                        DialogLayout.labeled("Prix", marketMessageFormatter.formatPrice(listing.price()))),
                "Acheter",
                () -> buy(clicker, listing, search),
                () -> open(clicker, search))));
    }

    private void buy(Player player, AuctionListing listing, AuctionSearch search) {
        try {
            AuctionPurchase purchase = auctionPurchaseService.buy(new PlayerId(player.getUniqueId()), listing.id());
            player.sendMessage(marketMessageFormatter.formatAuctionPurchase(auctionItemIcons.formatItem(listing.item()), purchase));
        } catch (MarketException refusal) {
            player.sendMessage(marketMessageFormatter.formatRefusal(refusal));
        }
        open(player, search);
    }
}
