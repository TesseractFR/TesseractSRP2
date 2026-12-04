package onl.tesseract.srp.market.domain.model.auction;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Taxe progressive de l'hôtel des ventes, prélevée sur le vendeur et retirée du jeu. Comme un impôt, chaque
 * tranche taxe seulement la part du prix qui tombe dans cette tranche : une vente un peu plus chère ne paie
 * donc jamais beaucoup plus d'un coup.
 *
 * @param brackets tranches de la moins chère à la plus chère, la première à partir de 0 lys
 */
public record AuctionTax(@NonNull List<AuctionTaxBracket> brackets) {
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    /** Vérifie que les tranches, lues dans la configuration, se suivent à partir de 0. */
    public AuctionTax {
        if (brackets.isEmpty() || brackets.getFirst().fromPrice().value().signum() != 0) {
            throw new IllegalArgumentException("La première tranche de la taxe commence à 0 lys : " + brackets);
        }
        for (int index = 1; index < brackets.size(); index++) {
            if (brackets.get(index).fromPrice().value().compareTo(brackets.get(index - 1).fromPrice().value()) <= 0) {
                throw new IllegalArgumentException("Les tranches de la taxe vont du prix le plus bas au plus haut : " + brackets);
            }
        }
        brackets = List.copyOf(brackets);
    }

    /** @return taxe due sur ce prix de vente, arrondie à l'unité inférieure */
    public MoneyValue computeTaxOn(@NonNull MoneyValue price) {
        BigDecimal taxInHundredths = BigDecimal.ZERO;
        for (int index = 0; index < brackets.size(); index++) {
            AuctionTaxBracket bracket = brackets.get(index);
            BigDecimal bracketEnd = index + 1 < brackets.size() ? brackets.get(index + 1).fromPrice().value() : price.value();
            BigDecimal taxedPart = price.value().min(bracketEnd).subtract(bracket.fromPrice().value()).max(BigDecimal.ZERO);
            taxInHundredths = taxInHundredths.add(taxedPart.multiply(BigDecimal.valueOf(bracket.ratePercent())));
        }
        return new MoneyValue(taxInHundredths.divide(ONE_HUNDRED, 0, RoundingMode.FLOOR));
    }

    /** @return le prix de vente avec la taxe due dessus */
    public TaxedSale applyTo(@NonNull MoneyValue price) {
        return new TaxedSale(price, computeTaxOn(price));
    }
}
