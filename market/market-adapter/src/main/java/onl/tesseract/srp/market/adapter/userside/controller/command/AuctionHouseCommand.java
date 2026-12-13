package onl.tesseract.srp.market.adapter.userside.controller.command;

import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.CommandBody;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.srp.common.adapter.SrpCommandInstanceProvider;
import onl.tesseract.srp.market.adapter.userside.controller.menu.auction.AuctionHouseMenu;
import onl.tesseract.srp.market.adapter.userside.controller.menu.auction.AuctionSellerMenus;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

/** Commande {@code /hdv} : ouvre l'hôtel des ventes. */
@Component
@Command(name = "hdv", playerOnly = true)
public class AuctionHouseCommand extends CommandContext {

    private final AuctionHouseMenu auctionHouseMenu;
    private final AuctionSellerMenus auctionSellerMenus;

    public AuctionHouseCommand(SrpCommandInstanceProvider provider, AuctionHouseMenu auctionHouseMenu,
                               AuctionSellerMenus auctionSellerMenus) {
        super(provider);
        this.auctionHouseMenu = auctionHouseMenu;
        this.auctionSellerMenus = auctionSellerMenus;
    }

    @CommandBody
    public void openAuctionHouse(Player sender) {
        auctionHouseMenu.open(sender);
    }

    @Command(name = "sell", description = "Mettre en vente un item de son inventaire.")
    public void openSellSelection(Player sender) {
        auctionSellerMenus.openSellSelection(sender, () -> auctionHouseMenu.open(sender));
    }
}
