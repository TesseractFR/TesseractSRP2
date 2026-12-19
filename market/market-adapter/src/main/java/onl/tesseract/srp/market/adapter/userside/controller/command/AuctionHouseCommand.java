package onl.tesseract.srp.market.adapter.userside.controller.command;

import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.srp.common.adapter.SrpCommandInstanceProvider;
import onl.tesseract.srp.market.adapter.userside.controller.menu.auction.AuctionSellerMenus;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

/** Commande {@code /hdv} : l'hôtel des ventes. */
@Component
@Command(name = "hdv", playerOnly = true)
public class AuctionHouseCommand extends CommandContext {

    private final AuctionSellerMenus auctionSellerMenus;

    public AuctionHouseCommand(SrpCommandInstanceProvider provider, AuctionSellerMenus auctionSellerMenus) {
        super(provider);
        this.auctionSellerMenus = auctionSellerMenus;
    }

    @Command(name = "sell", description = "Mettre en vente un item de son inventaire.")
    public void openSellSelection(Player sender) {
        auctionSellerMenus.openSellSelection(sender);
    }
}
