package onl.tesseract.srp.market.adapter.userside.controller.command;

import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.CommandBody;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.srp.common.adapter.SrpCommandInstanceProvider;
import onl.tesseract.srp.market.adapter.userside.controller.menu.auction.AuctionHouseMenu;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

/** Commande {@code /hdv} : ouvre l'hôtel des ventes. */
@Component
@Command(name = "hdv", playerOnly = true)
public class AuctionHouseCommand extends CommandContext {

    private final AuctionHouseMenu auctionHouseMenu;

    public AuctionHouseCommand(SrpCommandInstanceProvider provider, AuctionHouseMenu auctionHouseMenu) {
        super(provider);
        this.auctionHouseMenu = auctionHouseMenu;
    }

    @CommandBody
    public void openAuctionHouse(Player sender) {
        auctionHouseMenu.open(sender);
    }
}
