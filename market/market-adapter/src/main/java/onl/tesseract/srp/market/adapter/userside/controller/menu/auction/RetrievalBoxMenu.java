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
import onl.tesseract.srp.market.domain.model.auction.RetrievalItem;
import onl.tesseract.srp.market.domain.model.exception.MarketException;
import onl.tesseract.srp.market.domain.port.userside.auction.RetrievalBoxService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/** Boîte de retrait : les invendus, les annonces retirées et les achats faits avec un inventaire plein. */
public class RetrievalBoxMenu extends ItemAdderMenu {
    private static final String TEXTURE_ID = "tesseract:auction_retrieval_menu";
    /** Le titre d'un coffre commence à 8 pixels du bord gauche de la fenêtre. */
    private static final int TEXTURE_OFFSET = -8;
    private static final int BACK_COLUMN = 1;
    private static final int INFORMATION_COLUMN = 3;
    private static final int RETRIEVE_ALL_COLUMN = 5;

    private final RetrievalBoxService retrievalBoxService;
    private final AuctionItemIcons auctionItemIcons;
    private final MarketMessageFormatter marketMessageFormatter;
    private final Runnable back;
    private int page;

    /** @param back rouvre le menu précédent */
    public RetrievalBoxMenu(RetrievalBoxService retrievalBoxService, AuctionItemIcons auctionItemIcons,
                            MarketMessageFormatter marketMessageFormatter, Runnable back) {
        super(MenuSize.Six, TEXTURE_ID, "", null, TEXTURE_OFFSET);
        this.retrievalBoxService = retrievalBoxService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
        this.back = back;
    }

    @Override
    public void placeButtons(Player viewer) {
        List<MarketMenuEntry> entries = retrievalBoxService.findItemsByOwner(new PlayerId(viewer.getUniqueId())).stream()
                .map(retrievalItem -> createRetrievalEntry(viewer, retrievalItem))
                .toList();
        page = MarketMenuPages.place(this, entries, page, shownPage -> {
            page = shownPage;
            refresh(viewer);
        });
        addButton(MarketMenuPages.buttonSlot(BACK_COLUMN), MarketMenuIcons.createBackIcon(), back);
        addButton(MarketMenuPages.buttonSlot(INFORMATION_COLUMN), MarketMenuIcons.createInformationIcon(List.of(
                MenuLore.bullet("Tes invendus, tes annonces retirées"),
                MenuLore.bullet("et tes achats faits avec un inventaire plein"),
                MenuLore.bullet("Rien ne se perd : récupère-les quand tu veux"),
                Component.empty(),
                MenuLore.value("À récupérer", String.valueOf(entries.size()), NamedTextColor.WHITE))));
        ItemStack retrieveAllIcon = MarketMenuIcons.createIcon(new ItemStack(Material.HOPPER), MenuLore.name("Tout récupérer"), List.of(
                MenuLore.text("Ce qui ne rentre pas dans"),
                MenuLore.text("ton inventaire reste ici"),
                Component.empty(),
                MenuLore.action("Clique pour tout récupérer")));
        addButton(MarketMenuPages.buttonSlot(RETRIEVE_ALL_COLUMN), retrieveAllIcon, () -> retrieveAll(viewer));
    }

    private MarketMenuEntry createRetrievalEntry(Player viewer, RetrievalItem retrievalItem) {
        ItemStack icon = auctionItemIcons.createIcon(retrievalItem.item(), List.of(Component.empty(), MenuLore.action("Clique pour récupérer")));
        return MarketMenuEntry.of(icon, () -> retrieve(viewer, retrievalItem));
    }

    private void retrieve(Player viewer, RetrievalItem retrievalItem) {
        try {
            retrievalBoxService.retrieve(new PlayerId(viewer.getUniqueId()), retrievalItem.id());
            viewer.sendMessage(marketMessageFormatter.formatItemRetrieved(auctionItemIcons.formatItem(retrievalItem.item())));
        } catch (MarketException refusal) {
            viewer.sendMessage(marketMessageFormatter.formatRefusal(refusal));
        }
        refresh(viewer);
    }

    private void retrieveAll(Player viewer) {
        PlayerId playerId = new PlayerId(viewer.getUniqueId());
        int retrievedCount = retrievalBoxService.retrieveAll(playerId);
        int remainingCount = retrievalBoxService.findItemsByOwner(playerId).size();
        viewer.sendMessage(marketMessageFormatter.formatItemsRetrieved(retrievedCount, remainingCount));
        refresh(viewer);
    }
}
