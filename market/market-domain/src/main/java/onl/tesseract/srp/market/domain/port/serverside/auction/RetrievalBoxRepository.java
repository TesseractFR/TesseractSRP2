package onl.tesseract.srp.market.domain.port.serverside.auction;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.RetrievalItem;
import onl.tesseract.srp.market.domain.model.auction.RetrievalItemId;
import onl.tesseract.srp.market.domain.model.exception.RetrievalItemNotFoundException;

import java.util.List;

/** Port de persistance des boîtes de retrait. */
public interface RetrievalBoxRepository {
    /** Dépose l'objet dans la boîte de retrait du joueur. */
    void add(PlayerId owner, AuctionItem item);

    /**
     * @return l'objet
     * @throws RetrievalItemNotFoundException s'il n'est plus dans la boîte
     */
    RetrievalItem getById(RetrievalItemId itemId);

    /** @return les objets qui attendent le joueur, du plus ancien au plus récent, liste vide si aucun */
    List<RetrievalItem> findItemsByOwner(PlayerId owner);

    /** Retire l'objet de la boîte. Ne fait rien s'il n'y est plus. */
    void delete(RetrievalItemId itemId);
}
