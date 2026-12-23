package onl.tesseract.srp.market.domain.model.auction;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Taxe de l'hôtel des ventes, prélevée sur le vendeur au moment de la vente et retirée du jeu.
 *
 * @param ratePercent part du prix prélevée, de 0 à 100 %
 */
public record AuctionTax(int ratePercent) {
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    /** Vérifie que le taux, lu dans la configuration, est un pourcentage. */
    public AuctionTax {
        if (ratePercent < 0 || ratePercent > 100) {
            throw new IllegalArgumentException("Le taux de la taxe est entre 0 et 100 % : " + ratePercent);
        }
    }

    /** @return taxe due sur ce prix de vente, arrondie à l'unité inférieure */
    public MoneyValue computeTaxOn(@NonNull MoneyValue price) {
        return new MoneyValue(price.value().multiply(BigDecimal.valueOf(ratePercent)).divide(ONE_HUNDRED, 0, RoundingMode.FLOOR));
    }

    /** @return le prix de vente avec la taxe due dessus */
    public TaxedSale applyTo(@NonNull MoneyValue price) {
        return new TaxedSale(price, computeTaxOn(price));
    }
}
