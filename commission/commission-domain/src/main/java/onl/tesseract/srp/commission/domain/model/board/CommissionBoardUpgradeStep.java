package onl.tesseract.srp.commission.domain.model.board;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;

import java.util.List;

/**
 * Palier d'une amélioration.
 *
 * @param cost                 prix en lys, payé par la banque de la guilde
 * @param requiredBoardTier    tier du tableau minimal ; 1 pour le tier du tableau lui-même
 * @param deliveryRequirements livraisons à avoir faites, pour le tier du tableau ; liste vide pour les autres
 */
public record CommissionBoardUpgradeStep(@NonNull MoneyValue cost, int requiredBoardTier,
                                         @NonNull List<CommissionBoardDeliveryRequirement> deliveryRequirements) {

    /** Vérifie que le tier de tableau requis vaut au moins 1. */
    public CommissionBoardUpgradeStep {
        if (requiredBoardTier < 1) {
            throw new IllegalArgumentException("Le tier de tableau requis vaut au moins 1 : " + requiredBoardTier);
        }
        deliveryRequirements = List.copyOf(deliveryRequirements);
    }
}
