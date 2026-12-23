package onl.tesseract.srp.market.domain.port.serverside.auction;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;

/** Dépose les objets de l'hôtel des ventes dans la boîte aux lettres des joueurs. */
public interface MailboxPort {
    /** Dépose l'objet dans la boîte aux lettres du joueur, même s'il est hors ligne. */
    void deposit(PlayerId owner, AuctionItem item);
}
