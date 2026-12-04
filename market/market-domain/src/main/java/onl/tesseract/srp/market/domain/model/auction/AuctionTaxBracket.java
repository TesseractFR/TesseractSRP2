package onl.tesseract.srp.market.domain.model.auction;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;

/**
 * Tranche de la taxe de l'hôtel des ventes.
 *
 * @param fromPrice   prix à partir duquel la tranche s'applique
 * @param ratePercent taux appliqué à la part du prix qui tombe dans la tranche, entre 0 et 100 %
 */
public record AuctionTaxBracket(@NonNull MoneyValue fromPrice, int ratePercent) {

    /** Vérifie que le taux est entre 0 et 100 %. */
    public AuctionTaxBracket {
        if (ratePercent < 0 || ratePercent > 100) {
            throw new IllegalArgumentException("Le taux d'une tranche est entre 0 et 100 % : " + ratePercent);
        }
    }
}
