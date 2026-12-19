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
import onl.tesseract.srp.market.domain.model.auction.RetrievalItem;
import onl.tesseract.srp.market.domain.model.exception.MarketException;
import onl.tesseract.srp.market.domain.port.userside.auction.RetrievalBoxService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

import static net.kyori.adventure.text.Component.text;

/** Boîte de retrait : les invendus, les annonces retirées et les achats faits avec un inventaire plein. */
public class RetrievalBoxMenu extends PagedMenu {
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

    /** @param back rouvre le menu précédent */
    public RetrievalBoxMenu(RetrievalBoxService retrievalBoxService, AuctionItemIcons auctionItemIcons,
                            MarketMessageFormatter marketMessageFormatter, Runnable back) {
        super(TexturedMenuTitle.create(TEXTURE_ID, "", 0, TEXTURE_OFFSET), null);
        this.retrievalBoxService = retrievalBoxService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
        this.back = back;
    }

    @Override
    protected List<PagedMenuEntry> createEntries(Player viewer) {
        return retrievalBoxService.findItemsByOwner(new PlayerId(viewer.getUniqueId())).stream()
                .map(retrievalItem -> createRetrievalEntry(viewer, retrievalItem))
                .toList();
    }

    @Override
    protected void placeButtonRow(Player viewer) {
        addButton(buttonSlot(BACK_COLUMN), MarketMenuIcons.createBackIcon(), back);
        addButton(buttonSlot(INFORMATION_COLUMN), MarketMenuIcons.createInformationIcon(new ItemLoreBuilder()
                .bullet().append(text("Tes invendus, tes annonces retirées et tes achats faits avec un inventaire plein",
                        NamedTextColor.GRAY)).newline()
                .bullet().append(text("Rien ne se perd : récupère-les quand tu veux", NamedTextColor.GRAY)).newline()
                .newline()
                .addField(text("À récupérer"), text(getEntryCount(), NamedTextColor.WHITE))
                .get()));
        ItemStack retrieveAllIcon = MarketMenuIcons.createIcon(new ItemStack(Material.HOPPER),
                Component.text("Tout récupérer", NamedTextColor.GOLD), new ItemLoreBuilder()
                        .append(text("Ce qui ne rentre pas dans ton inventaire reste ici", NamedTextColor.GRAY))
                        .newline(2)
                        .action().append(text("Clique pour tout récupérer", NamedTextColor.YELLOW)).newline()
                        .get());
        addButton(buttonSlot(RETRIEVE_ALL_COLUMN), retrieveAllIcon, () -> retrieveAll(viewer));
    }

    private PagedMenuEntry createRetrievalEntry(Player viewer, RetrievalItem retrievalItem) {
        ItemStack icon = auctionItemIcons.createIcon(retrievalItem.item(), new ItemLoreBuilder().newline()
                .action().append(text("Clique pour récupérer", NamedTextColor.YELLOW)).newline().get());
        return new PagedMenuEntry(icon, () -> retrieve(viewer, retrievalItem));
    }

    private void retrieve(Player viewer, RetrievalItem retrievalItem) {
        try {
            retrievalBoxService.retrieve(new PlayerId(viewer.getUniqueId()), retrievalItem.id());
            viewer.sendMessage(marketMessageFormatter.formatItemRetrieved(auctionItemIcons.formatItem(retrievalItem.item())));
        } catch (MarketException refusal) {
            viewer.sendMessage(marketMessageFormatter.formatAuctionRefusal(refusal));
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
