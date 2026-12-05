package onl.tesseract.srp.commission.adapter.serverside.jpa;

import onl.tesseract.srp.commission.adapter.serverside.jpa.entity.CommissionDeliveredItemCountEntity;
import onl.tesseract.srp.commission.adapter.serverside.jpa.entity.CommissionEntity;
import onl.tesseract.srp.commission.adapter.serverside.jpa.repository.CommissionBoardJpaRepository;
import onl.tesseract.srp.commission.adapter.serverside.jpa.repository.CommissionDeliveredItemCountJpaRepository;
import onl.tesseract.srp.commission.adapter.serverside.jpa.repository.CommissionJpaRepository;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.commission.Commission;
import onl.tesseract.srp.commission.domain.model.commission.CommissionDelivery;
import onl.tesseract.srp.commission.domain.model.commission.CommissionDraft;
import onl.tesseract.srp.commission.domain.model.commission.CommissionId;
import onl.tesseract.srp.commission.domain.model.commission.CommissionType;
import onl.tesseract.srp.commission.domain.model.exception.CommissionNotAvailableException;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionRepository;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * Persiste les commissions dans la table {@code t_commissions} et les items livrés dans
 * {@code t_commission_delivered_items}.
 */
@Component
public class JpaCommissionRepository implements CommissionRepository {

    private final CommissionJpaRepository commissionJpaRepository;
    private final CommissionBoardJpaRepository commissionBoardJpaRepository;
    private final CommissionDeliveredItemCountJpaRepository commissionDeliveredItemCountJpaRepository;
    private final CommissionMapper commissionMapper;

    public JpaCommissionRepository(CommissionJpaRepository commissionJpaRepository,
                                   CommissionBoardJpaRepository commissionBoardJpaRepository,
                                   CommissionDeliveredItemCountJpaRepository commissionDeliveredItemCountJpaRepository,
                                   CommissionMapper commissionMapper) {
        this.commissionJpaRepository = commissionJpaRepository;
        this.commissionBoardJpaRepository = commissionBoardJpaRepository;
        this.commissionDeliveredItemCountJpaRepository = commissionDeliveredItemCountJpaRepository;
        this.commissionMapper = commissionMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Commission getById(CommissionId commissionId) {
        return commissionJpaRepository.findById(commissionId.value()).map(commissionMapper::toDomain)
                .orElseThrow(() -> new CommissionNotAvailableException(commissionId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Commission> findCommissionsByBoard(CommissionBoardId boardId) {
        return commissionJpaRepository.findByBoardIdOrderById(boardId.value()).stream()
                .map(commissionMapper::toDomain)
                .toList();
    }

    /**
     * Les items livrés sont comptés à la qualité demandée par la commission.
     *
     * @throws CommissionNotAvailableException si la commission n'existe plus
     */
    @Override
    @Transactional
    public void recordDelivery(CommissionDelivery delivery) {
        CommissionEntity commission = commissionJpaRepository.findById(delivery.commissionId().value())
                .orElseThrow(() -> new CommissionNotAvailableException(delivery.commissionId()));
        addDeliveredItems(commission, delivery.itemCount().value());
        commissionJpaRepository.addDeliveredQuantity(commission.getId(), delivery.itemCount().value());
        if (delivery.completesCommission()) {
            commissionBoardJpaRepository.incrementCompletedCommissionCount(delivery.boardId().value());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ItemQuantity countDeliveredItemsAtLeast(CommissionBoardId boardId, CommissionType type, Quality minimalQuality) {
        List<Quality> countedQualities = Arrays.stream(Quality.values())
                .filter(quality -> quality.isAtLeast(minimalQuality))
                .toList();
        return new ItemQuantity(commissionDeliveredItemCountJpaRepository.sumItemCount(boardId.value(), type, countedQualities));
    }

    private void addDeliveredItems(CommissionEntity commission, int itemCount) {
        CommissionDeliveredItemCountEntity deliveredItemCount = commissionDeliveredItemCountJpaRepository
                .findByBoardIdAndTypeAndMinimalQuality(commission.getBoardId(), commission.getType(), commission.getMinimalQuality())
                .orElseGet(() -> {
                    CommissionDeliveredItemCountEntity newCount = new CommissionDeliveredItemCountEntity();
                    newCount.setBoardId(commission.getBoardId());
                    newCount.setType(commission.getType());
                    newCount.setMinimalQuality(commission.getMinimalQuality());
                    return newCount;
                });
        deliveredItemCount.setItemCount(deliveredItemCount.getItemCount() + itemCount);
        commissionDeliveredItemCountJpaRepository.save(deliveredItemCount);
    }

    @Override
    @Transactional
    public void replaceCommissions(List<CommissionId> removedCommissions, List<CommissionDraft> newCommissions) {
        commissionJpaRepository.deleteAllByIdInBatch(removedCommissions.stream().map(CommissionId::value).toList());
        commissionJpaRepository.saveAll(newCommissions.stream().map(commissionMapper::toEntity).toList());
    }
}
