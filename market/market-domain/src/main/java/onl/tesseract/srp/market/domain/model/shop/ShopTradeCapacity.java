package onl.tesseract.srp.market.domain.model.shop;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;

/**
 * Ce qu'un joueur peut échanger avec un shop, pour le lui montrer avant qu'il choisisse sa quantité.
 *
 * @param shopQuantity   items que le shop peut fournir (son stock) ou recevoir (sa place libre)
 * @param playerQuantity items que le joueur peut recevoir (sa place libre) ou fournir (ce qu'il possède)
 */
public record ShopTradeCapacity(@NonNull ItemQuantity shopQuantity, @NonNull ItemQuantity playerQuantity) {

    /** @return la plus grande quantité échangeable, que le shop et le joueur peuvent tous deux suivre */
    public ItemQuantity getMaxQuantity() {
        return shopQuantity.min(playerQuantity);
    }
}
