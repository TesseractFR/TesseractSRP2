package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenu;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenuEntry;
import onl.tesseract.srp.common.adapter.userside.menu.TexturedMenuTitle;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionBrowsingService;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static net.kyori.adventure.text.Component.text;

/** Hôtel des ventes : les annonces en cours, de la plus récente à la plus ancienne. */
public class AuctionHouseMenu extends PagedMenu {
    private static final String TEXTURE_ID = "tesseract:auction_house_menu";
    /** Le titre d'un coffre commence à 8 pixels du bord gauche du menu. */
    private static final int TEXTURE_OFFSET = -8;
    private static final int INFORMATION_COLUMN = 4;
    private static final int CLOSE_COLUMN = 8;
    /** La base attribue les identifiants dans l'ordre de création : le plus grand est l'annonce la plus récente. */
    private static final Comparator<AuctionListing> MOST_RECENT_FIRST =
            Comparator.comparingLong((AuctionListing listing) -> listing.id().value()).reversed();

    private final AuctionBrowsingService auctionBrowsingService;
    private final AuctionItemIcons auctionItemIcons;
    private final MarketMessageFormatter marketMessageFormatter;
    private final Clock marketClock;

    public AuctionHouseMenu(AuctionBrowsingService auctionBrowsingService, AuctionItemIcons auctionItemIcons,
                            MarketMessageFormatter marketMessageFormatter, Clock marketClock) {
        super(TexturedMenuTitle.create(TEXTURE_ID, "", TexturedMenuTitle.DEFAULT_TITLE_COLOR, 0, TEXTURE_OFFSET), null);
        this.auctionBrowsingService = auctionBrowsingService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
        this.marketClock = marketClock;
    }

    /** Le nom d'un vendeur hors ligne est lu sur le disque : il n'est cherché qu'une fois, même s'il a plusieurs annonces. */
    @Override
    protected List<PagedMenuEntry> createEntries(Player viewer) {
        Map<PlayerId, String> sellerNames = new HashMap<>();
        return auctionBrowsingService.findOngoingListings().stream()
                .sorted(MOST_RECENT_FIRST)
                .map(listing -> createListingEntry(listing, sellerNames.computeIfAbsent(listing.seller(), AuctionHouseMenu::getPlayerName)))
                .toList();
    }

    @Override
    protected void placeButtonRow(Player viewer) {
        addButton(buttonSlot(INFORMATION_COLUMN), createInformationIcon());
        addButton(buttonSlot(CLOSE_COLUMN), MarketMenuIcons.createCloseIcon(), this::close);
    }

    private static String getPlayerName(PlayerId player) {
        return Optional.ofNullable(Bukkit.getOfflinePlayer(player.value()).getName()).orElse("?");
    }

    private PagedMenuEntry createListingEntry(AuctionListing listing, String sellerName) {
        Instant now = marketClock.instant();
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .newline()
                .append(text("Annonce", NamedTextColor.GOLD))
                .newline()
                .addField(text("Prix"), marketMessageFormatter.formatPrice(listing.price()))
                .addField(text("Vendeur"), text(sellerName, NamedTextColor.WHITE))
                .addField(text("Expire dans"),
                        text(marketMessageFormatter.formatRemainingTime(listing.expiresAt(), now), NamedTextColor.WHITE));
        return new PagedMenuEntry(auctionItemIcons.createIcon(listing.item(), lore.get()), () -> { });
    }

    private ItemStack createInformationIcon() {
        return MarketMenuIcons.createInformationIcon(new ItemLoreBuilder()
                .bullet().append(text("Les joueurs y vendent leurs items custom et leurs parchemins de contrat, à prix fixe,"
                        + " pour quelques jours", NamedTextColor.GRAY)).newline()
                .newline()
                .addField(text("Annonces en cours"), text(getEntryCount(), NamedTextColor.WHITE))
                .get());
    }
}
