package onl.tesseract.srp.market.domain.port.serverside.auction;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;

import java.util.List;

/** Port d'accès à l'inventaire d'un joueur connecté pour les objets de l'hôtel des ventes : items custom et parchemins. */
public interface AuctionInventoryPort {

    /** @return un lot par matériau et qualité d'item custom que le joueur possède, liste vide s'il n'en a aucun */
    List<CustomItemLot> findCustomItemLotsByPlayer(PlayerId player);

    /** @return les parchemins dont le contrat est encore valide que le joueur porte, liste vide s'il n'en a aucun */
    List<ContractScroll> findContractScrollsByPlayer(PlayerId player);

    /** @return {@code true} si l'inventaire du joueur contient l'objet, dans la quantité du lot */
    boolean hasItem(PlayerId player, AuctionItem item);

    /** @return {@code true} si l'inventaire a la place pour l'objet */
    boolean hasSpaceFor(PlayerId player, AuctionItem item);

    /** Retire l'objet de l'inventaire du joueur, au moment de sa mise en vente. L'appelant vérifie au préalable qu'il y est. */
    void remove(PlayerId player, AuctionItem item);

    /** Donne l'objet au joueur. L'appelant vérifie au préalable qu'il a la place. */
    void give(PlayerId player, AuctionItem item);

    /** @return le nombre d'items de ce matériau qui tiennent dans un emplacement d'inventaire, au moins 1 */
    int getMaxStackSize(MaterialName material);
}
