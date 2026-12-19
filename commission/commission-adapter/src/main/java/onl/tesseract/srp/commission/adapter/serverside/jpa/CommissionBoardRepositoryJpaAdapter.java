package onl.tesseract.srp.commission.adapter.serverside.jpa;

import onl.tesseract.srp.commission.adapter.serverside.jpa.entity.CommissionBoardEntity;
import onl.tesseract.srp.commission.adapter.serverside.jpa.repository.CommissionBoardJpaRepository;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.board.GuildCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.model.board.SpawnCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import onl.tesseract.srp.commission.domain.model.exception.CommissionBoardNotFoundException;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionBoardRepository;
import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.cache.UniqueIndex;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Persiste les tableaux dans la table {@code t_commission_boards}, avec un cache par identifiant, par guilde
 * et pour le tableau du spawn. Les tableaux en cache sont partagés : toute modification doit être suivie
 * d'un {@link #save}.
 */
@Component
public class CommissionBoardRepositoryJpaAdapter
        extends CachedRepositoryJpaAdapter<CommissionBoard, CommissionBoardId, CommissionBoardEntity, Long>
        implements CommissionBoardRepository {

    private static final UniqueIndex<GuildId, CommissionBoard> BY_GUILD = UniqueIndex.of("byGuild",
            board -> board instanceof GuildCommissionBoard guildBoard ? List.of(guildBoard.getGuildId()) : List.of());
    /** Une seule clé : le tableau du spawn est unique. */
    private static final UniqueIndex<Boolean, CommissionBoard> SPAWN = UniqueIndex.of("spawn",
            board -> board instanceof SpawnCommissionBoard ? List.of(true) : List.of());

    private final CommissionBoardJpaRepository commissionBoardJpaRepository;
    private final CommissionRepositoryJpaAdapter commissionRepository;
    private final CommissionBoardMapper commissionBoardMapper;

    public CommissionBoardRepositoryJpaAdapter(CommissionBoardJpaRepository commissionBoardJpaRepository,
                                               CommissionRepositoryJpaAdapter commissionRepository,
                                               CommissionBoardMapper commissionBoardMapper) {
        super(commissionBoardJpaRepository, AggregateCache.<CommissionBoardId, CommissionBoard>builder("commissionBoard")
                .identifiedBy(CommissionBoard::getId)
                .maximumSize(500)
                .uniqueIndex(BY_GUILD)
                .uniqueIndex(SPAWN)
                .build());
        this.commissionBoardJpaRepository = commissionBoardJpaRepository;
        this.commissionRepository = commissionRepository;
        this.commissionBoardMapper = commissionBoardMapper;
    }

    @Override
    @Transactional
    public SpawnCommissionBoard createSpawnBoard(int slotsPerType) {
        SpawnCommissionBoard board = commissionBoardMapper.toSpawnBoard(
                commissionBoardJpaRepository.save(commissionBoardMapper.toSpawnBoardEntity(slotsPerType)));
        getCache().put(board);
        return board;
    }

    @Override
    @Transactional
    public GuildCommissionBoard createGuildBoard(GuildId guildId, UsageTaxRate usageTaxRate) {
        GuildCommissionBoard board = commissionBoardMapper.toGuildBoard(commissionBoardJpaRepository.save(
                commissionBoardMapper.toGuildBoardEntity(guildId, usageTaxRate)));
        getCache().put(board);
        return board;
    }

    /**
     * Enregistre les niveaux et la taxe du tableau, puis le place dans le cache.
     *
     * @throws CommissionBoardNotFoundException si le tableau n'existe plus en base
     */
    @Override
    @Transactional
    public CommissionBoard save(CommissionBoard commissionBoard) {
        return super.save(commissionBoard);
    }

    @Override
    public Optional<SpawnCommissionBoard> findSpawnBoard() {
        return getCache().findByIndex(SPAWN, true, ignoredKey -> commissionBoardJpaRepository.findByGuildIdIsNull()
                        .map(this::findCachedOrBuild))
                .map(SpawnCommissionBoard.class::cast);
    }

    @Override
    public Optional<GuildCommissionBoard> findByGuild(GuildId guildId) {
        return getCache().findByIndex(BY_GUILD, guildId, guild -> commissionBoardJpaRepository.findByGuildId(guild.value())
                        .map(this::findCachedOrBuild))
                .map(GuildCommissionBoard.class::cast);
    }

    /**
     * Supprime le tableau de la guilde, ses commissions et ses items livrés, et les retire du cache.
     */
    @Override
    @Transactional
    public void deleteByGuild(GuildId guildId) {
        findByGuild(guildId).ifPresent(board -> deleteById(board.getId()));
    }

    /**
     * Supprime le tableau, ses commissions et ses items livrés, et les retire du cache.
     */
    @Override
    @Transactional
    public void deleteById(CommissionBoardId id) {
        commissionRepository.deleteAllByBoard(id);
        super.deleteById(id);
    }

    @Override
    protected RuntimeException notFound(CommissionBoardId id) {
        return new CommissionBoardNotFoundException(id);
    }

    @Override
    protected Long toEntityId(CommissionBoardId id) {
        return id.value();
    }

    @Override
    protected CommissionBoard toDomain(CommissionBoardEntity entity) {
        return commissionBoardMapper.toDomain(entity);
    }

    /**
     * Relit l'entité en base et n'y recopie que ce que le domaine peut modifier : le compteur de commissions
     * terminées n'est pas connu du domaine, seule la livraison l'incrémente en base.
     *
     * @throws CommissionBoardNotFoundException si le tableau n'existe plus en base
     */
    @Override
    protected CommissionBoardEntity toEntity(CommissionBoard commissionBoard) {
        CommissionBoardEntity entity = commissionBoardJpaRepository.findById(commissionBoard.getId().value())
                .orElseThrow(() -> new CommissionBoardNotFoundException(commissionBoard.getId()));
        commissionBoardMapper.copyChanges(commissionBoard, entity);
        return entity;
    }

    /**
     * Tableau en cache pour cette entité, sinon reconstitué depuis l'entité et mis en cache.
     */
    private CommissionBoard findCachedOrBuild(CommissionBoardEntity entity) {
        return getCache().find(new CommissionBoardId(entity.getId()), id -> Optional.of(toDomain(entity)))
                .orElseGet(() -> toDomain(entity));
    }
}
