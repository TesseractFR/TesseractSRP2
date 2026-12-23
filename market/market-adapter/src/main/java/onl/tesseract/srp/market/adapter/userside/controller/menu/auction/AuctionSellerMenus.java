package onl.tesseract.srp.market.adapter.userside.controller.menu.auction;

import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingService;
import onl.tesseract.srp.market.domain.port.userside.auction.AuctionTaxService;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

/** Ouvre les menus du côté vendeur de l'hôtel des ventes. */
@Component
public class AuctionSellerMenus {
    private final AuctionListingService auctionListingService;
    private final AuctionTaxService auctionTaxService;
    private final AuctionItemIcons auctionItemIcons;
    private final MarketMessageFormatter marketMessageFormatter;

    public AuctionSellerMenus(AuctionListingService auctionListingService, AuctionTaxService auctionTaxService,
                              AuctionItemIcons auctionItemIcons, MarketMessageFormatter marketMessageFormatter) {
        this.auctionListingService = auctionListingService;
        this.auctionTaxService = auctionTaxService;
        this.auctionItemIcons = auctionItemIcons;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    /** Ouvre le choix de l'item à vendre. */
    public void openSellSelection(Player player) {
        new AuctionSellMenu(auctionListingService, auctionTaxService, auctionItemIcons, marketMessageFormatter).open(player);
    }
}
