package onl.tesseract.srp.commission.adapter.serverside.jpa;

import onl.tesseract.srp.commission.adapter.serverside.jpa.entity.CommissionDeliveredItemCountEntity;
import onl.tesseract.srp.commission.adapter.serverside.jpa.entity.CommissionDeliveredItemCountKey;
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
import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.cache.MultiIndex;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Persiste les commissions dans la table {@code t_commissions} et les items livrés dans
 * {@code t_commission_delivered_items}. Les commissions sont en cache par identifiant et par tableau.
 */
@Component
public class CommissionRepositoryJpaAdapter extends CachedRepositoryJpaAdapter<Commission, CommissionId, CommissionEntity, Long>
        implements CommissionRepository {

    private static final MultiIndex<CommissionBoardId, Commission> BY_BOARD = MultiIndex.of("byBoard",
            commission -> List.of(commission.boardId()));

    private final CommissionJpaRepository commissionJpaRepository;
    private final CommissionBoardJpaRepository commissionBoardJpaRepository;
    private final CommissionDeliveredItemCountJpaRepository commissionDeliveredItemCountJpaRepository;
    private final CommissionMapper commissionMapper;

    public CommissionRepositoryJpaAdapter(CommissionJpaRepository commissionJpaRepository,
                                          CommissionBoardJpaRepository commissionBoardJpaRepository,
                                          CommissionDeliveredItemCountJpaRepository commissionDeliveredItemCountJpaRepository,
                                          CommissionMapper commissionMapper) {
        super(commissionJpaRepository, AggregateCache.<CommissionId, Commission>builder("commission")
                .identifiedBy(Commission::id)
                .maximumSize(5_000)
                .multiIndex(BY_BOARD)
                .build());
        this.commissionJpaRepository = commissionJpaRepository;
        this.commissionBoardJpaRepository = commissionBoardJpaRepository;
        this.commissionDeliveredItemCountJpaRepository = commissionDeliveredItemCountJpaRepository;
        this.commissionMapper = commissionMapper;
    }

    /**
     * Commissions du tableau, depuis le cache si la liste y est complète. Le cache ne gardant pas l'ordre,
     * elles sont triées par identifiant, qui suit l'ordre de création.
     */
    @Override
    public List<Commission> findCommissionsByBoard(CommissionBoardId boardId) {
        return getCache().findAllByIndex(BY_BOARD, boardId, board -> commissionJpaRepository.findByBoardIdOrderById(board.value())
                        .stream()
                        .map(commissionMapper::toDomain)
                        .toList())
                .stream()
                .sorted(Comparator.comparingLong(commission -> commission.id().value()))
                .toList();
    }

    /**
     * Les items livrés sont comptés à la qualité demandée par la commission. La commission mise à jour
     * remplace l'ancienne dans le cache.
     *
     * @throws CommissionNotAvailableException si la commission n'existe plus
     */
    @Override
    @Transactional
    public void recordDelivery(CommissionDelivery delivery) {
        CommissionEntity commission = commissionJpaRepository.findById(delivery.commissionId().value())
                .orElseThrow(() -> new CommissionNotAvailableException(delivery.commissionId()));
        addDeliveredItems(commission, delivery.itemCount().value());
        commission.setDeliveredQuantity(commission.getDeliveredQuantity() + delivery.itemCount().value());
        commissionJpaRepository.save(commission);
        getCache().put(commissionMapper.toDomain(commission));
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

    /**
     * Les commissions retirées quittent le cache ; les nouvelles y entrent avec l'identifiant attribué par la base.
     */
    @Override
    @Transactional
    public void replaceCommissions(List<CommissionId> removedCommissions, List<CommissionDraft> newCommissions) {
        commissionJpaRepository.deleteAllByIdInBatch(removedCommissions.stream().map(CommissionId::value).toList());
        removedCommissions.forEach(getCache()::evict);
        commissionJpaRepository.saveAll(newCommissions.stream().map(draft -> commissionMapper.toEntity(draft)).toList())
                .forEach(entity -> getCache().put(commissionMapper.toDomain(entity)));
    }

    /**
     * Supprime les commissions d'un tableau et leurs items livrés, et retire ces commissions du cache.
     * Appelé à la suppression du tableau.
     */
    @Transactional
    public void deleteAllByBoard(CommissionBoardId boardId) {
        List<Commission> commissions = findCommissionsByBoard(boardId);
        commissionJpaRepository.deleteByBoardId(boardId.value());
        commissionDeliveredItemCountJpaRepository.deleteByBoardId(boardId.value());
        commissions.forEach(commission -> getCache().evict(commission.id()));
    }

    @Override
    protected RuntimeException notFound(CommissionId id) {
        return new CommissionNotAvailableException(id);
    }

    @Override
    protected Long toEntityId(CommissionId id) {
        return id.value();
    }

    @Override
    protected Commission toDomain(CommissionEntity entity) {
        return commissionMapper.toDomain(entity);
    }

    @Override
    protected CommissionEntity toEntity(Commission commission) {
        return commissionMapper.toEntity(commission);
    }

    private void addDeliveredItems(CommissionEntity commission, int itemCount) {
        CommissionDeliveredItemCountKey key = new CommissionDeliveredItemCountKey(commission.getBoardId(), commission.getType(),
                commission.getMinimalQuality());
        CommissionDeliveredItemCountEntity deliveredItemCount = commissionDeliveredItemCountJpaRepository.findById(key)
                .orElseGet(() -> new CommissionDeliveredItemCountEntity(key, 0));
        deliveredItemCount.setItemCount(deliveredItemCount.getItemCount() + itemCount);
        commissionDeliveredItemCountJpaRepository.save(deliveredItemCount);
    }
}
