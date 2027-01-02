package onl.tesseract.srp.market.adapter.userside.controller.command;

import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.commandBuilder.annotation.CommandBody;
import onl.tesseract.srp.common.adapter.SrpCommandInstanceProvider;
import onl.tesseract.srp.market.adapter.userside.controller.menu.auction.AuctionHouseMenu;
import onl.tesseract.srp.market.adapter.userside.controller.menu.auction.AuctionItemIcons;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionBrowsingService;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.time.Clock;

/** Commande {@code /hdv} : ouvre l'hôtel des ventes. */
@Component
@Command(name = "hdv", playerOnly = true)
public class AuctionHouseCommand extends CommandContext {

    private final AuctionBrowsingService auctionBrowsingService;
    private final AuctionItemIcons auctionItemIcons;
    private final MarketMessageFormatter marketMessageFormatter;
    private final Clock marketClock;

    public AuctionHouseCommand(SrpCommandInstanceProvider provider, AuctionBrowsingService auctionBrowsingService,
                               AuctionItemIcons auctionItemIcons, MarketMessageFormatter marketMessageFormatter, Clock marketClock) {
        super(provider);
        this.auctionBrowsingService = auctionBrowsingService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
        this.marketClock = marketClock;
    }

    @CommandBody
    public void openAuctionHouse(Player sender) {
        new AuctionHouseMenu(auctionBrowsingService, auctionItemIcons, marketMessageFormatter, marketClock).open(sender);
    }
}
