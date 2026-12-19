package onl.tesseract.srp.territory.adapter.serverside.repository;

import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.cache.UniqueIndex;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.territory.adapter.serverside.entity.GuildEntity;
import onl.tesseract.srp.territory.domain.model.exception.GuildNotFoundException;
import onl.tesseract.srp.territory.domain.model.guild.Guild;
import onl.tesseract.srp.territory.domain.model.guild.GuildMember;
import onl.tesseract.srp.territory.domain.model.guild.enums.GuildRole;
import onl.tesseract.srp.territory.domain.port.serverside.GuildRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Persistance des guildes, avec un cache par identifiant et des index par membre, par nom et par chef.
 * Les guildes en cache sont partagées : toute modification doit être suivie d'un {@link #save}.
 * Les chunks d'une guilde sont lus avec elle mais écrits par {@link TerritoryChunkRepositoryJpaAdapter}.
 */
@Repository
public class GuildRepositoryJpaAdapter extends CachedRepositoryJpaAdapter<Guild, UUID, GuildEntity, UUID>
        implements GuildRepository {

    private static final UniqueIndex<UUID, Guild> BY_MEMBER = UniqueIndex.of("byMember",
            guild -> guild.getMembers().stream().map(GuildMember::getPlayerID).toList());
    private static final UniqueIndex<String, Guild> BY_NAME = UniqueIndex.of("byName",
            guild -> List.of(guild.getName()));
    private static final UniqueIndex<UUID, Guild> BY_LEADER = UniqueIndex.of("byLeader",
            guild -> List.of(guild.getLeaderId()));

    private final GuildJpaRepository guildJpaRepository;
    private final TerritoryChunkJpaRepository chunkJpaRepository;

    public GuildRepositoryJpaAdapter(GuildJpaRepository guildJpaRepository,
                                     TerritoryChunkJpaRepository chunkJpaRepository) {
        super(guildJpaRepository, AggregateCache.<UUID, Guild>builder("guild")
                .identifiedBy(Guild::getId)
                .maximumSize(200)
                .uniqueIndex(BY_MEMBER)
                .uniqueIndex(BY_NAME)
                .uniqueIndex(BY_LEADER)
                .build());
        this.guildJpaRepository = guildJpaRepository;
        this.chunkJpaRepository = chunkJpaRepository;
    }

    @Override
    public Guild findByPlayer(UUID player) {
        return findGuildByMember(player);
    }

    @Override
    public Guild findGuildByName(String name) {
        return getCache().findByIndex(BY_NAME, name,
                        guildName -> Optional.ofNullable(guildJpaRepository.findGuildByName(guildName))
                                .map(this::findCachedOrBuild))
                .orElse(null);
    }

    @Override
    public Guild findGuildByLeader(UUID leaderID) {
        return getCache().findByIndex(BY_LEADER, leaderID,
                        leader -> Optional.ofNullable(guildJpaRepository.findGuildByLeader(leader))
                                .map(this::findCachedOrBuild))
                .orElse(null);
    }

    /**
     * Seul l'identifiant de la guilde est lu en base : la guilde elle-même vient du cache si elle y est.
     */
    @Override
    public Guild findGuildByMember(UUID memberID) {
        return getCache().findByIndex(BY_MEMBER, memberID,
                        member -> guildJpaRepository.findGuildIdByMember(member).flatMap(this::findById))
                .orElse(null);
    }

    /**
     * Rôle lu sur la guilde du joueur, via le cache.
     */
    @Override
    public GuildRole findMemberRole(UUID playerID) {
        return Optional.ofNullable(findGuildByMember(playerID))
                .map(guild -> guild.getMemberRole(playerID))
                .orElse(null);
    }

    /**
     * Lit toutes les guildes en base, mais rend les instances déjà en cache plutôt que d'en créer de nouvelles.
     */
    @Override
    public Collection<Guild> findAll() {
        return guildJpaRepository.findAll().stream()
                .map(this::findCachedOrBuild)
                .toList();
    }

    /**
     * Supprime les chunks de la guilde, puis la guilde, et la retire du cache. Les chunks restés dans le
     * cache des chunks sont retirés à leur prochaine lecture, leur guilde n'existant plus.
     */
    @Override
    public void deleteById(UUID id) {
        chunkJpaRepository.deleteAllByGuildId(id);
        super.deleteById(id);
    }

    @Override
    protected RuntimeException notFound(UUID id) {
        return new GuildNotFoundException(id);
    }

    @Override
    protected UUID toEntityId(UUID id) {
        return id;
    }

    /**
     * Reconstitue la guilde avec les coordonnées de ses chunks.
     */
    @Override
    protected Guild toDomain(GuildEntity entity) {
        return entity.toDomain(findChunkCoords(entity.getId()));
    }

    @Override
    protected GuildEntity toEntity(Guild guild) {
        return GuildEntity.fromDomain(guild);
    }

    /**
     * Guilde en cache pour cette entité, sinon reconstituée depuis l'entité et mise en cache.
     */
    private Guild findCachedOrBuild(GuildEntity entity) {
        return getCache().find(entity.getId(), id -> Optional.of(toDomain(entity)))
                .orElseGet(() -> toDomain(entity));
    }

    private List<ChunkCoord> findChunkCoords(UUID guildId) {
        return chunkJpaRepository.findGuildChunks(guildId).stream()
                .map(chunk -> chunk.getChunkEntityId().toDomain())
                .toList();
    }
}
