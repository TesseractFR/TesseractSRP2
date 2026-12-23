package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import io.papermc.paper.registry.data.dialog.body.DialogBody;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.dialog.DialogLayout;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenu;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenuEntry;
import onl.tesseract.srp.common.adapter.userside.menu.TexturedMenuTitle;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ConfirmationDialog;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ListingDialog;
import onl.tesseract.srp.market.adapter.userside.controller.dialog.ListingInput;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import onl.tesseract.srp.market.domain.model.auction.ListingQuota;
import onl.tesseract.srp.market.domain.model.auction.TaxedSale;
import onl.tesseract.srp.market.domain.model.exception.MarketException;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionTaxService;
import org.bukkit.entity.Player;

import java.util.Comparator;
import java.util.List;

import static net.kyori.adventure.text.Component.text;

/**
 * Choix d'un item custom de l'inventaire du joueur à mettre en vente ; un clic ouvre le formulaire de quantité et de
 * prix, puis la confirmation.
 */
public class AuctionSellMenu extends PagedMenu {
    private static final String TEXTURE_ID = "tesseract:auction_sell_menu";
    /** Le titre d'un coffre commence à 8 pixels du bord gauche de la fenêtre. */
    private static final int TEXTURE_OFFSET = -8;
    private static final int INFORMATION_COLUMN = 4;

    private final AuctionListingService auctionListingService;
    private final AuctionTaxService auctionTaxService;
    private final AuctionItemIcons auctionItemIcons;
    private final MarketMessageFormatter marketMessageFormatter;

    public AuctionSellMenu(AuctionListingService auctionListingService, AuctionTaxService auctionTaxService,
                           AuctionItemIcons auctionItemIcons, MarketMessageFormatter marketMessageFormatter) {
        super(TexturedMenuTitle.create(TEXTURE_ID, "", TexturedMenuTitle.DEFAULT_TITLE_COLOR, 0, TEXTURE_OFFSET), null);
        this.auctionListingService = auctionListingService;
        this.auctionTaxService = auctionTaxService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    @Override
    protected List<PagedMenuEntry> createEntries(Player viewer) {
        List<PagedMenuEntry> entries = findOwnedLots(viewer).stream()
                .map(ownedLot -> createSellableEntry(viewer, ownedLot))
                .toList();
        if (entries.isEmpty()) {
            viewer.sendMessage(marketMessageFormatter.formatNoCustomItemToSell());
        }
        return entries;
    }

    @Override
    protected void placeButtonRow(Player viewer) {
        ListingQuota quota = auctionListingService.getQuota(new PlayerId(viewer.getUniqueId()));
        addButton(buttonSlot(INFORMATION_COLUMN), MarketMenuIcons.createInformationIcon(new ItemLoreBuilder()
                .bullet().append(text("Les items custom de ton inventaire", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Choisis un item, puis sa quantité et son prix", NamedTextColor.GRAY)).newline()
                .bullet().append(text("L'item quitte ton inventaire à la mise en vente", NamedTextColor.GRAY)).newline()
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
                        () -> viewer.sendMessage(marketMessageFormatter.formatInvalidListingNumber()))));
    }

    private static List<Component> createSellableLore() {
        return new ItemLoreBuilder().newline()
                .action().append(text("Clique pour mettre en vente", NamedTextColor.YELLOW)).newline()
                .get();
    }

    private void confirmListing(Player viewer, CustomItemLot ownedLot, ListingInput input) {
        try {
            CustomItemLot lot = new CustomItemLot(ownedLot.material(), ownedLot.quality(), new ItemQuantity(input.quantity()));
            openConfirmation(viewer, lot, MoneyValue.of(input.price()));
        } catch (MarketException refusal) {
            viewer.sendMessage(marketMessageFormatter.formatAuctionRefusal(refusal));
        }
    }

    /**
     * Rappelle le lot, son prix et les frais du vendeur avant de mettre en vente : les frais en rouge, et la somme
     * touchée en vert et en gras, pour qu'elle se distingue du prix affiché.
     */
    private void openConfirmation(Player viewer, CustomItemLot lot, MoneyValue price) {
        TaxedSale taxedSale = auctionTaxService.computeTaxedSale(price);
        List<DialogBody> body = DialogLayout.body(auctionItemIcons.createIcon(lot, List.of()), auctionItemIcons.formatLot(lot),
                DialogLayout.labeled("Prix initial", marketMessageFormatter.formatPrice(price)),
                DialogLayout.labeled("Dépôt (payé maintenant)", formatFee(auctionListingService.getDeposit(lot))),
                DialogLayout.labeled("Taxe (retenue à la vente)", formatFee(taxedSale.tax())),
                Component.empty(),
                Component.text("Tu recevras : ", NamedTextColor.WHITE, TextDecoration.BOLD)
                        .append(Component.text(marketMessageFormatter.formatAmount(taxedSale.getSellerEarnings()), NamedTextColor.GREEN)));
        viewer.showDialog(ConfirmationDialog.build(DialogLayout.title("Confirmer la mise en vente", NamedTextColor.GOLD), body,
                "Mettre en vente",
                () -> list(viewer, lot, price),
                () -> open(viewer)));
    }

    private Component formatFee(MoneyValue fee) {
        return Component.text(marketMessageFormatter.formatAmount(fee), NamedTextColor.RED);
    }

    private void list(Player viewer, CustomItemLot lot, MoneyValue price) {
        try {
            MoneyValue deposit = auctionListingService.getDeposit(lot);
            AuctionListing listing = auctionListingService.createListing(new PlayerId(viewer.getUniqueId()), lot, price);
            viewer.sendMessage(marketMessageFormatter.formatListingCreated(auctionItemIcons.formatLot(lot), listing, deposit));
        } catch (MarketException refusal) {
            viewer.sendMessage(marketMessageFormatter.formatAuctionRefusal(refusal));
            open(viewer);
        }
    }
}
