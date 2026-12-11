package onl.tesseract.srp.commission.adapter.serverside.jpa;

import onl.tesseract.srp.commission.adapter.serverside.jpa.entity.CommissionBoardEntity;
import onl.tesseract.srp.commission.adapter.serverside.jpa.repository.CommissionBoardJpaRepository;
import onl.tesseract.srp.commission.adapter.serverside.jpa.repository.CommissionJpaRepository;
import onl.tesseract.srp.commission.adapter.serverside.jpa.repository.CommissionDeliveredItemCountJpaRepository;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.GuildCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.model.board.SpawnCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import onl.tesseract.srp.commission.domain.model.exception.CommissionBoardNotFoundException;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionBoardRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Persiste les tableaux dans la table {@code t_commission_boards}. */
@Component
public class JpaCommissionBoardRepository implements CommissionBoardRepository {

    private final CommissionBoardJpaRepository commissionBoardJpaRepository;
    private final CommissionJpaRepository commissionJpaRepository;
    private final CommissionDeliveredItemCountJpaRepository commissionDeliveredItemCountJpaRepository;
    private final CommissionBoardMapper commissionBoardMapper;

    public JpaCommissionBoardRepository(CommissionBoardJpaRepository commissionBoardJpaRepository,
                                        CommissionJpaRepository commissionJpaRepository,
                                        CommissionDeliveredItemCountJpaRepository commissionDeliveredItemCountJpaRepository,
                                        CommissionBoardMapper commissionBoardMapper) {
        this.commissionBoardJpaRepository = commissionBoardJpaRepository;
        this.commissionJpaRepository = commissionJpaRepository;
        this.commissionDeliveredItemCountJpaRepository = commissionDeliveredItemCountJpaRepository;
        this.commissionBoardMapper = commissionBoardMapper;
    }

    @Override
    @Transactional
    public SpawnCommissionBoard createSpawnBoard(int slotsPerType) {
        return commissionBoardMapper.toSpawnBoard(commissionBoardJpaRepository.save(commissionBoardMapper.toNewSpawnBoardEntity(slotsPerType)));
    }

    @Override
    @Transactional
    public GuildCommissionBoard createGuildBoard(GuildId guildId, UsageTaxRate usageTaxRate) {
        return commissionBoardMapper.toGuildBoard(commissionBoardJpaRepository.save(
                commissionBoardMapper.toNewGuildBoardEntity(guildId, usageTaxRate)));
    }

    /** Le compteur de commissions terminées n'est pas recopié : seule la livraison l'incrémente, en base. */
    @Override
    @Transactional
    public void save(CommissionBoard commissionBoard) {
        CommissionBoardId boardId = commissionBoard.getId();
        CommissionBoardEntity entity = commissionBoardJpaRepository.findById(boardId.value())
                .orElseThrow(() -> new CommissionBoardNotFoundException(boardId));
        commissionBoardMapper.copyChanges(commissionBoard, entity);
        commissionBoardJpaRepository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public CommissionBoard getById(CommissionBoardId boardId) {
        return commissionBoardJpaRepository.findById(boardId.value()).map(commissionBoardMapper::toDomain)
                .orElseThrow(() -> new CommissionBoardNotFoundException(boardId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SpawnCommissionBoard> findSpawnBoard() {
        return commissionBoardJpaRepository.findByGuildIdIsNull().map(commissionBoardMapper::toSpawnBoard);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GuildCommissionBoard> findByGuild(GuildId guildId) {
        return commissionBoardJpaRepository.findByGuildId(guildId.value().toString()).map(commissionBoardMapper::toGuildBoard);
    }

    @Override
    @Transactional
    public void deleteByGuild(GuildId guildId) {
        commissionBoardJpaRepository.findByGuildId(guildId.value().toString()).ifPresent(entity -> {
            commissionJpaRepository.deleteByBoardId(entity.getId());
            commissionDeliveredItemCountJpaRepository.deleteByBoardId(entity.getId());
            commissionBoardJpaRepository.deleteById(entity.getId());
        });
    }
}
