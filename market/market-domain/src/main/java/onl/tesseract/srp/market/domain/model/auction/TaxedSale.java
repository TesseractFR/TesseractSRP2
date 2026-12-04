package onl.tesseract.srp.market.domain.model.auction;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.domain.model.exception.InvalidListingPriceException;

/**
 * Prix d'une vente à l'hôtel des ventes, et la taxe prélevée dessus sur le vendeur.
 *
 * @param price prix payé par l'acheteur, strictement positif comme celui d'une annonce
 * @param tax   taxe retirée du jeu, au plus le prix
 */
public record TaxedSale(@NonNull MoneyValue price, @NonNull MoneyValue tax) {

    /**
     * Vérifie que la taxe ne dépasse pas le prix.
     *
     * @throws InvalidListingPriceException si le prix est nul : il vient de la saisie du vendeur, avant même la mise en vente
     */
    public TaxedSale {
        AuctionListingDraft.requirePositivePrice(price);
        if (tax.value().compareTo(price.value()) > 0) {
            throw new IllegalArgumentException("La taxe " + tax.value() + " dépasse le prix " + price.value());
        }
    }

    /** @return somme touchée par le vendeur : le prix, taxe déduite */
    public MoneyValue getSellerEarnings() {
        return new MoneyValue(price.value().subtract(tax.value()));
    }
}
