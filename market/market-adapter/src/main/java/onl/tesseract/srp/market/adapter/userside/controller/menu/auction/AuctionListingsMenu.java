package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.srp.common.adapter.userside.menu.ItemAdderMenu;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuEntry;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuPages;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MenuLore;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.ListingQuota;
import onl.tesseract.srp.market.domain.model.exception.MarketException;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingWithdrawalService;
import org.bukkit.entity.Player;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Annonces en cours du joueur à l'hôtel des ventes ; un clic en retire une. */
public class AuctionListingsMenu extends ItemAdderMenu {
    private static final String TEXTURE_ID = "tesseract:auction_listings_menu";
    /** Le titre d'un coffre commence à 8 pixels du bord gauche de la fenêtre. */
    private static final int TEXTURE_OFFSET = -8;
    private static final int BACK_COLUMN = 1;
    private static final int INFORMATION_COLUMN = 4;

    private final AuctionListingService auctionListingService;
    private final AuctionListingWithdrawalService auctionListingWithdrawalService;
    private final AuctionItemIcons auctionItemIcons;
    private final MarketMessageFormatter marketMessageFormatter;
    private final Clock marketClock;
    private final Runnable back;
    private int page;

    /** @param back rouvre le menu précédent */
    public AuctionListingsMenu(AuctionListingService auctionListingService, AuctionListingWithdrawalService auctionListingWithdrawalService,
                               AuctionItemIcons auctionItemIcons,
                               MarketMessageFormatter marketMessageFormatter, Clock marketClock, Runnable back) {
        super(MenuSize.Six, TEXTURE_ID, "", null, TEXTURE_OFFSET);
        this.auctionListingService = auctionListingService;
        this.auctionListingWithdrawalService = auctionListingWithdrawalService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
        this.marketClock = marketClock;
        this.back = back;
    }

    @Override
    public void placeButtons(Player viewer) {
        PlayerId playerId = new PlayerId(viewer.getUniqueId());
        Instant now = marketClock.instant();
        List<MarketMenuEntry> entries = auctionListingService.findListingsBySeller(playerId).stream()
                .map(listing -> createListingEntry(viewer, listing, now))
                .toList();
        page = MarketMenuPages.place(this, entries, page, shownPage -> {
            page = shownPage;
            refresh(viewer);
        });
        ListingQuota quota = auctionListingService.getQuota(playerId);
        addButton(MarketMenuPages.buttonSlot(BACK_COLUMN), MarketMenuIcons.createBackIcon(), back);
        addButton(MarketMenuPages.buttonSlot(INFORMATION_COLUMN), MarketMenuIcons.createInformationIcon(List.of(
                MenuLore.bullet("Tes annonces en cours à l'hôtel des ventes"),
                MenuLore.bullet("Retirer une annonce renvoie l'objet"),
                MenuLore.bullet("dans ta boîte de retrait"),
                MenuLore.bullet("Un invendu y part aussi à l'expiration"),
                MenuLore.bullet("Ton grade limite tes annonces en même temps"),
                Component.empty(),
                MenuLore.value("Annonces", marketMessageFormatter.formatListingQuota(quota)))));
    }

    private MarketMenuEntry createListingEntry(Player viewer, AuctionListing listing, Instant now) {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(MenuLore.section("Annonce"));
        lore.add(MenuLore.value("Prix", marketMessageFormatter.formatPrice(listing.price())));
        lore.add(listing.isExpiredAt(now)
                ? MenuLore.value("Expire dans", "expirée", NamedTextColor.RED)
                : MenuLore.value("Expire dans", marketMessageFormatter.formatRemainingTime(listing.expiresAt(), now), NamedTextColor.WHITE));
        lore.add(Component.empty());
        lore.add(MenuLore.action("Clique pour retirer l'annonce"));
        return MarketMenuEntry.of(auctionItemIcons.createIcon(listing.item(), lore), () -> withdraw(viewer, listing));
    }

    private void withdraw(Player viewer, AuctionListing listing) {
        try {
            auctionListingWithdrawalService.withdraw(new PlayerId(viewer.getUniqueId()), listing.id());
            viewer.sendMessage(marketMessageFormatter.formatListingWithdrawn(auctionItemIcons.formatItem(listing.item())));
        } catch (MarketException refusal) {
            viewer.sendMessage(marketMessageFormatter.formatRefusal(refusal));
        }
        refresh(viewer);
    }
}
