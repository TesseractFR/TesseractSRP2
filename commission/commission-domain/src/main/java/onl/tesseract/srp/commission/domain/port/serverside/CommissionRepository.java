package onl.tesseract.srp.commission.domain.port.serverside;

import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.commission.Commission;
import onl.tesseract.srp.commission.domain.model.commission.CommissionDraft;
import onl.tesseract.srp.commission.domain.model.commission.CommissionId;
import onl.tesseract.srp.commission.domain.model.commission.CommissionType;
import onl.tesseract.srp.commission.domain.model.commission.CommissionDelivery;
import onl.tesseract.srp.commission.domain.model.exception.CommissionNotAvailableException;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.port.serverside.Repository;

import java.util.List;

/**
 * Port de persistance des commissions et de leurs livraisons. {@link #getById} lève
 * {@link CommissionNotAvailableException} si la commission n'existe plus.
 */
public interface CommissionRepository extends Repository<Commission, CommissionId> {
    /** @return les commissions du tableau, de la plus ancienne à la plus récente, liste vide si aucune */
    List<Commission> findCommissionsByBoard(CommissionBoardId boardId);

    /**
     * Enregistre en une seule transaction la progression de la commission, le compteur de commissions
     * terminées du tableau et celui des items livrés, compté à la qualité minimale de la commission.
     * Les gains ne passent pas par ce port.
     *
     * @throws CommissionNotAvailableException si la commission n'existe plus
     */
    void recordDelivery(CommissionDelivery delivery);

    /** @return items livrés sur ce tableau, sur des commissions de ce type qui demandaient cette qualité ou une qualité supérieure */
    ItemQuantity countDeliveredItemsAtLeast(CommissionBoardId boardId, CommissionType type, Quality minimalQuality);

    /** Supprime {@code removedCommissions} et enregistre {@code newCommissions} en une seule transaction. */
    void replaceCommissions(List<CommissionId> removedCommissions, List<CommissionDraft> newCommissions);
}
