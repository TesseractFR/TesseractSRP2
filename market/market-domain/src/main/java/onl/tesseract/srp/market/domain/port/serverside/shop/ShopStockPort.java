package onl.tesseract.srp.market.domain.port.serverside.shop;

import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;

/** Port d'accès au coffre d'un shop, qui porte son stock. Un coffre agrandi en double coffre compte en entier. */
public interface ShopStockPort {
    /** @return nombre d'items de ce matériau dans le coffre */
    ItemQuantity countItems(ShopLocation location, MaterialName material);

    /** @return nombre d'items de ce matériau que le coffre peut encore recevoir */
    ItemQuantity getFreeSpace(ShopLocation location, MaterialName material);

    /** Retire les items du coffre. L'appelant vérifie au préalable qu'ils y sont. */
    void removeItems(ShopLocation location, MaterialName material, ItemQuantity quantity);

    /** Dépose les items dans le coffre. L'appelant vérifie au préalable qu'il a la place. */
    void addItems(ShopLocation location, MaterialName material, ItemQuantity quantity);
}
