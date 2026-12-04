package onl.tesseract.srp.commission.domain.model.board;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;

/**
 * Avancement d'un tableau sur une condition de livraison d'un palier.
 *
 * @param deliveredItemCount items déjà livrés qui comptent pour cette condition
 */
public record CommissionBoardDeliveryProgress(@NonNull CommissionBoardDeliveryRequirement requirement, @NonNull ItemQuantity deliveredItemCount) {

    /** @return {@code true} si le tableau a reçu assez d'items pour cette condition */
    public boolean isMet() {
        return !deliveredItemCount.isLessThan(requirement.itemCount());
    }
}
