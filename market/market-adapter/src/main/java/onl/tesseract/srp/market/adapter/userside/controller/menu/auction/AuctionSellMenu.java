package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.srp.common.adapter.userside.menu.ItemAdderMenu;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ConfirmationDialog;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.DialogLayout;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ListingDialog;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ListingInput;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuEntry;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuPages;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MenuLore;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import onl.tesseract.srp.market.domain.model.auction.ListingQuota;
import onl.tesseract.srp.market.domain.model.auction.TaxedSale;
import onl.tesseract.srp.market.domain.model.exception.MarketException;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionTaxService;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Choix d'un objet de l'inventaire du joueur à mettre en vente, item custom ou parchemin de contrat ; un clic ouvre
 * le formulaire de quantité et de prix (de prix seul pour un parchemin), puis la confirmation avec la taxe.
 */
public class AuctionSellMenu extends ItemAdderMenu {
    private static final String TEXTURE_ID = "tesseract:auction_sell_menu";
    /** Le titre d'un coffre commence à 8 pixels du bord gauche de la fenêtre. */
    private static final int TEXTURE_OFFSET = -8;
    private static final int BACK_COLUMN = 1;
    private static final int INFORMATION_COLUMN = 4;

    private final AuctionListingService auctionListingService;
    private final AuctionTaxService auctionTaxService;
    private final AuctionItemIcons auctionItemIcons;
    private final MarketMessageFormatter marketMessageFormatter;
    private final Runnable back;
    private final Consumer<Player> showListings;
    private int page;

    /**
     * @param back         rouvre le menu précédent
     * @param showListings ouvre les annonces du joueur, une fois sa mise en vente faite
     */
    public AuctionSellMenu(AuctionListingService auctionListingService, AuctionTaxService auctionTaxService,
                           AuctionItemIcons auctionItemIcons, MarketMessageFormatter marketMessageFormatter, Runnable back,
                           Consumer<Player> showListings) {
        super(MenuSize.Six, TEXTURE_ID, "", null, TEXTURE_OFFSET);
        this.auctionListingService = auctionListingService;
        this.auctionTaxService = auctionTaxService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
        this.back = back;
        this.showListings = showListings;
    }

    @Override
    public void placeButtons(Player viewer) {
        List<MarketMenuEntry> entries = new ArrayList<>();
        findOwnedLots(viewer).forEach(ownedLot -> entries.add(createSellableEntry(viewer, ownedLot)));
        auctionListingService.findSellableScrollsBySeller(new PlayerId(viewer.getUniqueId()))
                .forEach(scroll -> entries.add(createSellableEntry(viewer, scroll)));
        if (entries.isEmpty()) {
            viewer.sendMessage(marketMessageFormatter.formatNoCustomItemToSell());
        }
        page = MarketMenuPages.place(this, entries, page, shownPage -> {
            page = shownPage;
            refresh(viewer);
        });
        ListingQuota quota = auctionListingService.getQuota(new PlayerId(viewer.getUniqueId()));
        addButton(MarketMenuPages.buttonSlot(BACK_COLUMN), MarketMenuIcons.createBackIcon(), back);
        addButton(MarketMenuPages.buttonSlot(INFORMATION_COLUMN), MarketMenuIcons.createInformationIcon(List.of(
                MenuLore.bullet("Les items custom et les parchemins"),
                MenuLore.bullet("de contrat de ton inventaire"),
                MenuLore.bullet("Choisis un objet, puis sa quantité et son prix"),
                MenuLore.bullet("Un parchemin se vend au plus une part"),
                MenuLore.bullet("de la récompense de son contrat"),
                MenuLore.bullet("La taxe et ton gain s'affichent avant"),
                MenuLore.bullet("de confirmer la mise en vente"),
                MenuLore.bullet("L'objet quitte ton inventaire à la mise en vente"),
                Component.empty(),
                MenuLore.value("Annonces", marketMessageFormatter.formatListingQuota(quota)))));
    }

    /** @return les lots que le joueur peut vendre, triés par nom affiché puis par qualité */
    private List<CustomItemLot> findOwnedLots(Player viewer) {
        return auctionListingService.findSellableLotsBySeller(new PlayerId(viewer.getUniqueId())).stream()
                .sorted(Comparator.comparing((CustomItemLot lot) -> auctionItemIcons.getDisplayName(lot.material()))
                        .thenComparing(CustomItemLot::quality))
                .toList();
    }

    private MarketMenuEntry createSellableEntry(Player viewer, CustomItemLot ownedLot) {
        return MarketMenuEntry.of(
                auctionItemIcons.createIcon(ownedLot, List.of(Component.empty(), MenuLore.action("Clique pour mettre en vente"))),
                () -> viewer.showDialog(ListingDialog.build(
                        auctionItemIcons.createIcon(ownedLot, List.of()),
                        auctionItemIcons.formatMaterial(ownedLot.material(), ownedLot.quality()),
                        ownedLot.quantity().value(),
                        input -> confirmListing(viewer, ownedLot, input),
                        () -> viewer.sendMessage(marketMessageFormatter.formatInvalidNumber()))));
    }

    private MarketMenuEntry createSellableEntry(Player viewer, ContractScroll scroll) {
        return MarketMenuEntry.of(
                auctionItemIcons.createIcon(scroll, List.of(Component.empty(), MenuLore.action("Clique pour mettre en vente"))),
                () -> {
                    try {
                        MoneyValue maxPrice = auctionListingService.getScrollMaxPrice(scroll);
                        viewer.showDialog(ListingDialog.buildForScroll(
                                auctionItemIcons.createIcon(scroll, List.of()),
                                auctionItemIcons.formatItem(scroll),
                                marketMessageFormatter.formatPrice(maxPrice),
                                price -> confirmListing(viewer, scroll, price),
                                () -> viewer.sendMessage(marketMessageFormatter.formatInvalidNumber())));
                    } catch (MarketException refusal) {
                        viewer.sendMessage(marketMessageFormatter.formatRefusal(refusal));
                    }
                });
    }

    private void confirmListing(Player viewer, CustomItemLot ownedLot, ListingInput input) {
        try {
            confirmListing(viewer, new CustomItemLot(ownedLot.material(), ownedLot.quality(), new ItemQuantity(input.quantity())), input.price());
        } catch (MarketException refusal) {
            viewer.sendMessage(marketMessageFormatter.formatRefusal(refusal));
        }
    }

    /** Annonce la taxe et le gain net avant de mettre en vente. */
    private void confirmListing(Player viewer, AuctionItem item, int price) {
        try {
            TaxedSale sale = auctionTaxService.computeTaxedSale(MoneyValue.of(price));
            List<Component> lines = List.of(
                    DialogLayout.labeled("Prix", marketMessageFormatter.formatPrice(sale.price())),
                    DialogLayout.labeled("Taxe", Component.text("- " + marketMessageFormatter.formatAmount(sale.tax()), NamedTextColor.RED)),
                    DialogLayout.labeled("Tu recevras", Component.text(marketMessageFormatter.formatAmount(sale.getSellerEarnings()), NamedTextColor.GREEN)));
            viewer.showDialog(ConfirmationDialog.build(DialogLayout.title("Confirmer la mise en vente", NamedTextColor.GOLD),
                    DialogLayout.header(auctionItemIcons.createIcon(item, List.of()), auctionItemIcons.formatItem(item)), lines, "Mettre en vente",
                    () -> list(viewer, item, sale),
                    () -> open(viewer)));
        } catch (MarketException refusal) {
            viewer.sendMessage(marketMessageFormatter.formatRefusal(refusal));
        }
    }

    private void list(Player viewer, AuctionItem item, TaxedSale sale) {
        try {
            AuctionListing listing = auctionListingService.createListing(new PlayerId(viewer.getUniqueId()), item, sale.price());
            viewer.sendMessage(marketMessageFormatter.formatListingCreated(auctionItemIcons.formatItem(item), listing, sale));
            showListings.accept(viewer);
        } catch (MarketException refusal) {
            viewer.sendMessage(marketMessageFormatter.formatRefusal(refusal));
            open(viewer);
        }
    }
}
