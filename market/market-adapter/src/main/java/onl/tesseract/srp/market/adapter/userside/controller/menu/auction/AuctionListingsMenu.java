package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenu;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenuEntry;
import onl.tesseract.srp.common.adapter.userside.menu.TexturedMenuTitle;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.ListingQuota;
import onl.tesseract.srp.market.domain.model.exception.MarketException;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingWithdrawalService;
import org.bukkit.entity.Player;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import static net.kyori.adventure.text.Component.text;

/** Annonces en cours du joueur à l'hôtel des ventes ; un clic en retire une. */
public class AuctionListingsMenu extends PagedMenu {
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

    /** @param back rouvre le menu précédent */
    public AuctionListingsMenu(AuctionListingService auctionListingService, AuctionListingWithdrawalService auctionListingWithdrawalService,
                               AuctionItemIcons auctionItemIcons,
                               MarketMessageFormatter marketMessageFormatter, Clock marketClock, Runnable back) {
        super(TexturedMenuTitle.create(TEXTURE_ID, "", 0, TEXTURE_OFFSET), null);
        this.auctionListingService = auctionListingService;
        this.auctionListingWithdrawalService = auctionListingWithdrawalService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
        this.marketClock = marketClock;
        this.back = back;
    }

    @Override
    protected List<PagedMenuEntry> createEntries(Player viewer) {
        Instant now = marketClock.instant();
        return auctionListingService.findListingsBySeller(new PlayerId(viewer.getUniqueId())).stream()
                .map(listing -> createListingEntry(viewer, listing, now))
                .toList();
    }

    @Override
    protected void placeButtonRow(Player viewer) {
        ListingQuota quota = auctionListingService.getQuota(new PlayerId(viewer.getUniqueId()));
        addButton(buttonSlot(BACK_COLUMN), MarketMenuIcons.createBackIcon(), back);
        addButton(buttonSlot(INFORMATION_COLUMN), MarketMenuIcons.createInformationIcon(new ItemLoreBuilder()
                .bullet().append(text("Tes annonces en cours à l'hôtel des ventes", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Retirer une annonce renvoie l'objet dans ta boîte de retrait", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Un invendu y part aussi à l'expiration", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Le dépôt d'une annonce retirée ou invendue n'est pas rendu", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Ton grade limite tes annonces en même temps", NamedTextColor.GRAY)).newline()
                .newline()
                .addField(text("Annonces"), marketMessageFormatter.formatListingQuota(quota))
                .get()));
    }

    private PagedMenuEntry createListingEntry(Player viewer, AuctionListing listing, Instant now) {
        List<Component> lore = new ItemLoreBuilder()
                .newline()
                .append(text("Annonce", NamedTextColor.GOLD))
                .newline()
                .addField(text("Prix"), marketMessageFormatter.formatPrice(listing.price()))
                .addField(text("Expire dans"),
                        text(listing.isExpiredAt(now) ? "expirée" : marketMessageFormatter.formatRemainingTime(listing.expiresAt(), now),
                                listing.isExpiredAt(now) ? NamedTextColor.RED : NamedTextColor.WHITE))
                .newline()
                .action().append(text("Clique pour retirer l'annonce", NamedTextColor.YELLOW)).newline()
                .get();
        return new PagedMenuEntry(auctionItemIcons.createIcon(listing.item(), lore), () -> withdraw(viewer, listing));
    }

    private void withdraw(Player viewer, AuctionListing listing) {
        try {
            auctionListingWithdrawalService.withdraw(new PlayerId(viewer.getUniqueId()), listing.id());
            viewer.sendMessage(marketMessageFormatter.formatListingWithdrawn(auctionItemIcons.formatItem(listing.item())));
        } catch (MarketException refusal) {
            viewer.sendMessage(marketMessageFormatter.formatAuctionRefusal(refusal));
        }
        refresh(viewer);
    }
}
