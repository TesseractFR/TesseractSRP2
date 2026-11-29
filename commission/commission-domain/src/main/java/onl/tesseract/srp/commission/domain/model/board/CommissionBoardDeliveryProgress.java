package onl.tesseract.srp.commission.domain.model.board;

import lombok.NonNull;

/**
 * Avancement d'un tableau sur une condition de livraison d'un palier.
 *
 * @param deliveredItemCount items déjà livrés qui comptent pour cette condition
 */
public record CommissionBoardDeliveryProgress(@NonNull CommissionBoardDeliveryRequirement requirement, int deliveredItemCount) {

    /** Vérifie que le nombre d'items livrés n'est pas négatif. */
    public CommissionBoardDeliveryProgress {
        if (deliveredItemCount < 0) {
            throw new IllegalArgumentException("Le nombre d'items livrés ne peut pas être négatif : " + deliveredItemCount);
        }
    }

    /** @return {@code true} si le tableau a reçu assez d'items pour cette condition */
    public boolean isMet() {
        return deliveredItemCount >= requirement.itemCount();
    }
}
