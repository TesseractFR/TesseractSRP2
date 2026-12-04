package onl.tesseract.srp.market.domain.model.shop;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;

/**
 * Conditions d'un shop, saisies par son propriétaire : ce qu'il fait, et le prix d'un item.
 *
 * @param mode      le shop vend l'item, ou il le rachète
 * @param unitPrice prix d'un item ; 0 pour un shop de dons, où l'item s'échange gratuitement
 */
public record ShopTerms(@NonNull ShopMode mode, @NonNull MoneyValue unitPrice) {

    /** @return {@code true} si le shop vend l'item aux joueurs */
    public boolean isSelling() {
        return mode == ShopMode.SELLING;
    }

    /** @return {@code true} si le shop rachète l'item aux joueurs */
    public boolean isBuying() {
        return mode == ShopMode.BUYING;
    }
}
