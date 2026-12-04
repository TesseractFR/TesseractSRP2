package onl.tesseract.srp.market.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;

/** Port d'accès à l'inventaire d'un joueur connecté. */
public interface PlayerInventoryPort {
    /** @return nombre d'items vanilla simples de ce matériau dans l'inventaire */
    ItemQuantity countItems(PlayerId player, MaterialName material);

    /** @return nombre d'items de ce matériau que l'inventaire peut encore recevoir */
    ItemQuantity getFreeSpace(PlayerId player, MaterialName material);

    /** Retire les items de l'inventaire. L'appelant vérifie au préalable qu'ils y sont. */
    void removeItems(PlayerId player, MaterialName material, ItemQuantity quantity);

    /** Donne les items au joueur. L'appelant vérifie au préalable qu'il a la place. */
    void giveItems(PlayerId player, MaterialName material, ItemQuantity quantity);
}
