package onl.tesseract.srp.commission.domain.model.commission;

import lombok.NonNull;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardPart;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.MaterialName;

/**
 * Commission d'un tableau. Plusieurs joueurs y contribuent jusqu'à ce que {@code quantity} items soient livrés.
 *
 * @param deliveredQuantity quantité déjà livrée, entre zéro et {@code quantity}
 * @param reward            récompense totale, figée à la génération
 */
public record Commission(@NonNull CommissionId id, @NonNull CommissionBoardId boardId, @NonNull CommissionBoardPart part,
                         @NonNull CommissionType type, @NonNull MaterialName material, int quantity,
                         int deliveredQuantity, @NonNull Quality minimalQuality, @NonNull MoneyValue reward) {

    /** Vérifie que la quantité demandée vaut au moins 1 et que la quantité livrée reste entre zéro et elle. */
    public Commission {
        if (quantity < 1) {
            throw new IllegalArgumentException("La quantité d'une commission doit être au moins 1 : " + quantity);
        }
        if (deliveredQuantity < 0 || deliveredQuantity > quantity) {
            throw new IllegalArgumentException("La quantité livrée doit être entre 0 et " + quantity + " : " + deliveredQuantity);
        }
    }

    /** @return quantité qu'il reste à livrer */
    public int getRemainingQuantity() {
        return quantity - deliveredQuantity;
    }

    /** @return {@code true} quand toute la quantité est livrée */
    public boolean isCompleted() {
        return getRemainingQuantity() == 0;
    }

    /** @return {@code true} si la commission est dans cette partie du tableau et de ce type */
    public boolean belongsTo(CommissionBoardPart boardPart, CommissionType commissionType) {
        return part == boardPart && type == commissionType;
    }

    /** @return part de la récompense rapportée par les {@code itemCount} prochains items */
    public int computeRewardShareFor(int itemCount) {
        return computeProgressShareOf(reward.value().intValueExact(), itemCount);
    }

    /**
     * La part est calculée à partir de la progression totale, si bien que la somme des parts vaut
     * exactement {@code total}, quel que soit le découpage des livraisons.
     *
     * @param total montant réparti sur toute la commission : sa récompense, ou l'XP qu'elle donne à la guilde
     * @param itemCount entre zéro et la quantité restante
     * @return part de {@code total} rapportée par les {@code itemCount} prochains items
     */
    public int computeProgressShareOf(int total, int itemCount) {
        if (total < 0) {
            throw new IllegalArgumentException("Le montant à répartir ne peut pas être négatif : " + total);
        }
        if (itemCount < 0 || itemCount > getRemainingQuantity()) {
            throw new IllegalArgumentException("Le nombre d'items doit être entre 0 et " + getRemainingQuantity() + " : " + itemCount);
        }
        return computeTotalShareAfter(total, deliveredQuantity + itemCount) - computeTotalShareAfter(total, deliveredQuantity);
    }

    private int computeTotalShareAfter(int total, int totalDeliveredQuantity) {
        return (int) Math.round((double) total * totalDeliveredQuantity / quantity);
    }
}
