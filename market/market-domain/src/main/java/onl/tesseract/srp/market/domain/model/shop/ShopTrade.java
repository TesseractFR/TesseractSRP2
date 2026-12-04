package onl.tesseract.srp.market.domain.model.shop;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.exception.InvalidTradeQuantityException;

/**
 * Transaction avec un shop : ce qui s'échange, et à quel prix.
 *
 * @param itemCount  nombre d'items échangés, au moins 1
 * @param totalPrice somme payée ou touchée par le joueur
 */
public record ShopTrade(@NonNull ShopId shopId, @NonNull MaterialName material, @NonNull ItemQuantity itemCount, @NonNull MoneyValue totalPrice) {

    /** @throws InvalidTradeQuantityException si aucun item n'est échangé : la quantité vient de la saisie du joueur */
    public ShopTrade {
        if (itemCount.isZero()) {
            throw new InvalidTradeQuantityException(itemCount);
        }
    }
}
