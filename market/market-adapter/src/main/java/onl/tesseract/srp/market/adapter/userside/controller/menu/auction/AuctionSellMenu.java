package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import io.papermc.paper.registry.data.dialog.body.DialogBody;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenu;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenuEntry;
import onl.tesseract.srp.common.adapter.userside.menu.TexturedMenuTitle;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ConfirmationDialog;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.DialogLayout;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ListingDialog;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ListingInput;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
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

import static net.kyori.adventure.text.Component.text;

/**
 * Choix d'un objet de l'inventaire du joueur à mettre en vente, item custom ou parchemin de contrat ; un clic ouvre
 * le formulaire de quantité et de prix (de prix seul pour un parchemin), puis la confirmation.
 */
public class AuctionSellMenu extends PagedMenu {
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
    private final Consumer<Player> afterListing;

    /**
     * @param back         rouvre le menu précédent
     * @param afterListing ce que le joueur voit une fois sa mise en vente faite
     */
    public AuctionSellMenu(AuctionListingService auctionListingService, AuctionTaxService auctionTaxService,
                           AuctionItemIcons auctionItemIcons, MarketMessageFormatter marketMessageFormatter, Runnable back,
                           Consumer<Player> afterListing) {
        super(TexturedMenuTitle.create(TEXTURE_ID, "", 0, TEXTURE_OFFSET), null);
        this.auctionListingService = auctionListingService;
        this.auctionTaxService = auctionTaxService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
        this.back = back;
        this.afterListing = afterListing;
    }

    @Override
    protected List<PagedMenuEntry> createEntries(Player viewer) {
        List<PagedMenuEntry> entries = new ArrayList<>();
        findOwnedLots(viewer).forEach(ownedLot -> entries.add(createSellableEntry(viewer, ownedLot)));
        auctionListingService.findSellableScrollsBySeller(new PlayerId(viewer.getUniqueId()))
                .forEach(scroll -> entries.add(createSellableEntry(viewer, scroll)));
        if (entries.isEmpty()) {
            viewer.sendMessage(marketMessageFormatter.formatNoCustomItemToSell());
        }
        return entries;
    }

    @Override
    protected void placeButtonRow(Player viewer) {
        ListingQuota quota = auctionListingService.getQuota(new PlayerId(viewer.getUniqueId()));
        addButton(buttonSlot(BACK_COLUMN), MarketMenuIcons.createBackIcon(), back);
        addButton(buttonSlot(INFORMATION_COLUMN), MarketMenuIcons.createInformationIcon(new ItemLoreBuilder()
                .bullet().append(text("Les items custom et les parchemins de contrat de ton inventaire", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Choisis un objet, puis sa quantité et son prix", NamedTextColor.GRAY)).newline()
                .bullet().append(text("L'objet quitte ton inventaire à la mise en vente", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Tu paies un dépôt par stack, qui ne t'est jamais rendu", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Une taxe est retenue sur le prix à la vente", NamedTextColor.GRAY)).newline()
                .newline()
                .addField(text("Annonces"), marketMessageFormatter.formatListingQuota(quota))
                .get()));
    }

    /** @return les lots que le joueur peut vendre, triés par nom affiché puis par qualité */
    private List<CustomItemLot> findOwnedLots(Player viewer) {
        return auctionListingService.findSellableLotsBySeller(new PlayerId(viewer.getUniqueId())).stream()
                .sorted(Comparator.comparing((CustomItemLot lot) -> auctionItemIcons.getDisplayName(lot.material()))
                        .thenComparing(CustomItemLot::quality))
                .toList();
    }

    private PagedMenuEntry createSellableEntry(Player viewer, CustomItemLot ownedLot) {
        return new PagedMenuEntry(
                auctionItemIcons.createIcon(ownedLot, createSellableLore()),
                () -> viewer.showDialog(ListingDialog.build(
                        auctionItemIcons.createIcon(ownedLot, List.of()),
                        auctionItemIcons.formatMaterial(ownedLot.material(), ownedLot.quality()),
                        ownedLot.quantity().value(),
                        input -> confirmListing(viewer, ownedLot, input),
                        () -> viewer.sendMessage(marketMessageFormatter.formatInvalidNumber()))));
    }

    private PagedMenuEntry createSellableEntry(Player viewer, ContractScroll scroll) {
        return new PagedMenuEntry(
                auctionItemIcons.createIcon(scroll, createSellableLore()),
                () -> viewer.showDialog(ListingDialog.buildForScroll(
                        auctionItemIcons.createIcon(scroll, List.of()),
                        auctionItemIcons.formatItem(scroll),
                        price -> confirmListing(viewer, scroll, price),
                        () -> viewer.sendMessage(marketMessageFormatter.formatInvalidNumber()))));
    }

    private static List<Component> createSellableLore() {
        return new ItemLoreBuilder().newline()
                .action().append(text("Clique pour mettre en vente", NamedTextColor.YELLOW)).newline()
                .get();
    }

    private void confirmListing(Player viewer, CustomItemLot ownedLot, ListingInput input) {
        try {
            confirmListing(viewer, new CustomItemLot(ownedLot.material(), ownedLot.quality(), new ItemQuantity(input.quantity())), input.price());
        } catch (MarketException refusal) {
            viewer.sendMessage(marketMessageFormatter.formatAuctionRefusal(refusal));
        }
    }

    /**
     * Rappelle l'objet, son prix et les frais du vendeur avant de mettre en vente : les frais en rouge, et la somme
     * touchée en vert et en gras, pour qu'elle se distingue du prix affiché.
     */
    private void confirmListing(Player viewer, AuctionItem item, int price) {
        MoneyValue listingPrice = MoneyValue.of(price);
        TaxedSale taxedSale = auctionTaxService.computeTaxedSale(listingPrice);
        List<DialogBody> body = DialogLayout.body(auctionItemIcons.createIcon(item, List.of()), auctionItemIcons.formatItem(item),
                DialogLayout.labeled("Prix initial", marketMessageFormatter.formatPrice(listingPrice)),
                DialogLayout.labeled("Dépôt (payé maintenant)", formatFee(auctionListingService.getDeposit(item))),
                DialogLayout.labeled("Taxe (retenue à la vente)", formatFee(taxedSale.tax())),
                Component.empty(),
                Component.text("Tu recevras : ", NamedTextColor.WHITE, TextDecoration.BOLD)
                        .append(Component.text(marketMessageFormatter.formatAmount(taxedSale.getSellerEarnings()), NamedTextColor.GREEN)));
        viewer.showDialog(ConfirmationDialog.build(DialogLayout.title("Confirmer la mise en vente", NamedTextColor.GOLD), body,
                "Mettre en vente",
                () -> list(viewer, item, listingPrice),
                () -> open(viewer)));
    }

    private Component formatFee(MoneyValue fee) {
        return Component.text(marketMessageFormatter.formatAmount(fee), NamedTextColor.RED);
    }

    private void list(Player viewer, AuctionItem item, MoneyValue price) {
        try {
            MoneyValue deposit = auctionListingService.getDeposit(item);
            AuctionListing listing = auctionListingService.createListing(new PlayerId(viewer.getUniqueId()), item, price);
            viewer.sendMessage(marketMessageFormatter.formatListingCreated(auctionItemIcons.formatItem(item), listing, deposit));
            afterListing.accept(viewer);
        } catch (MarketException refusal) {
            viewer.sendMessage(marketMessageFormatter.formatAuctionRefusal(refusal));
            open(viewer);
        }
    }
}
