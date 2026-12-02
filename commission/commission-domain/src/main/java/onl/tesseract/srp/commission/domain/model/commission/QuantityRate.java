package onl.tesseract.srp.commission.domain.model.commission;

import onl.tesseract.srp.common.domain.model.item.ItemQuantity;

/**
 * Coefficient appliqué à la quantité tirée d'une commission selon sa qualité minimale : plus la qualité
 * demandée est haute, plus la quantité baisse.
 *
 * @param value coefficient multiplicateur, strictement positif
 */
public record QuantityRate(double value) {

    /** Coefficient neutre : la quantité reste inchangée. */
    public static final QuantityRate NEUTRAL = new QuantityRate(1);

    public QuantityRate {
        if (value <= 0) {
            throw new IllegalArgumentException("Le coefficient de quantité doit être strictement positif : " + value);
        }
    }

    /** @return {@code quantité × coefficient}, arrondi à l'unité la plus proche, avec un minimum de un */
    public ItemQuantity applyTo(ItemQuantity quantity) {
        if (quantity.isZero()) {
            throw new IllegalArgumentException("La quantité doit être au moins 1");
        }
        return new ItemQuantity((int) Math.max(1, Math.round(quantity.value() * value)));
    }
}
