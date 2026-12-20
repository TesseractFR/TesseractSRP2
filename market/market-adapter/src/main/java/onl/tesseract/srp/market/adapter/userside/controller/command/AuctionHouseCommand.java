package onl.tesseract.srp.market.adapter.userside.controller.command;

import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.CommandBody;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.srp.common.adapter.SrpCommandInstanceProvider;
import onl.tesseract.srp.market.adapter.userside.controller.menu.auction.AuctionHouseMenu;
import onl.tesseract.srp.market.adapter.userside.controller.menu.auction.AuctionItemIcons;
import onl.tesseract.srp.market.adapter.userside.controller.menu.auction.AuctionSellerMenus;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionBrowsingService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionPurchaseService;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.time.Clock;

/** Commande {@code /hdv} : ouvre l'hôtel des ventes. */
@Component
@Command(name = "hdv", playerOnly = true)
public class AuctionHouseCommand extends CommandContext {

    private final AuctionBrowsingService auctionBrowsingService;
    private final AuctionPurchaseService auctionPurchaseService;
    private final AuctionListingService auctionListingService;
    private final AuctionItemIcons auctionItemIcons;
    private final MarketMessageFormatter marketMessageFormatter;
    private final Clock marketClock;
    private final AuctionSellerMenus auctionSellerMenus;

    public AuctionHouseCommand(SrpCommandInstanceProvider provider, AuctionBrowsingService auctionBrowsingService,
                               AuctionPurchaseService auctionPurchaseService, AuctionListingService auctionListingService,
                               AuctionItemIcons auctionItemIcons, MarketMessageFormatter marketMessageFormatter,
                               Clock marketClock, AuctionSellerMenus auctionSellerMenus) {
        super(provider);
        this.auctionBrowsingService = auctionBrowsingService;
        this.auctionPurchaseService = auctionPurchaseService;
        this.auctionListingService = auctionListingService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
        this.marketClock = marketClock;
        this.auctionSellerMenus = auctionSellerMenus;
    }

    @CommandBody
    public void openAuctionHouse(Player sender) {
        createAuctionHouseMenu().open(sender);
    }

    @Command(name = "sell", description = "Mettre en vente un item de son inventaire.")
    public void openSellSelection(Player sender) {
        auctionSellerMenus.openSellSelection(sender, () -> createAuctionHouseMenu().open(sender));
    }

    /** Chaque ouverture a son menu, qui garde la recherche du joueur. */
    private AuctionHouseMenu createAuctionHouseMenu() {
        return new AuctionHouseMenu(auctionBrowsingService, auctionPurchaseService, auctionListingService, auctionItemIcons,
                marketMessageFormatter, marketClock, auctionSellerMenus);
    }
}
