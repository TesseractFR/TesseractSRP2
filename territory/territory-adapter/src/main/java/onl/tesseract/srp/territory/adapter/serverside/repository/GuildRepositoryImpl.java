package onl.tesseract.srp.territory.adapter.serverside.repository;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.territory.adapter.serverside.cache.TerritoryCacheNames;
import onl.tesseract.srp.territory.adapter.serverside.entity.GuildEntity;
import onl.tesseract.srp.territory.domain.model.TerritoryChunk;
import onl.tesseract.srp.territory.domain.model.guild.Guild;
import onl.tesseract.srp.territory.domain.model.guild.GuildMember;
import onl.tesseract.srp.territory.domain.model.guild.enums.GuildRole;
import onl.tesseract.srp.territory.domain.port.serverside.GuildRepository;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@Repository
public class GuildRepositoryImpl implements GuildRepository {

    private final GuildJpaRepository jpaRepository;
    private final TerritoryChunkJpaRepository chunkJpaRepository;
    private final Cache guildCache;
    private final Cache guildIdByMemberCache;
    private final Cache chunkCache;

    public GuildRepositoryImpl(GuildJpaRepository jpaRepository,
                               TerritoryChunkJpaRepository chunkJpaRepository,
                               CacheManager cacheManager) {
        this.jpaRepository = jpaRepository;
        this.chunkJpaRepository = chunkJpaRepository;
        this.guildCache = Objects.requireNonNull(cacheManager.getCache(TerritoryCacheNames.GUILD));
        this.guildIdByMemberCache = Objects.requireNonNull(cacheManager.getCache(TerritoryCacheNames.GUILD_ID_BY_MEMBER));
        this.chunkCache = Objects.requireNonNull(cacheManager.getCache(TerritoryCacheNames.CHUNK));
    }

    /**
     * Exécuté seulement si la guilde n'est pas en cache : la nouvelle instance remplace l'ancienne,
     * donc les chunks en cache qui pointent vers l'ancienne sont retirés.
     */
    @Override
    @Cacheable(cacheNames = TerritoryCacheNames.GUILD, unless = "#result == null")
    public Guild getById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomainReplacingCachedChunks).orElse(null);
    }

    @Override
    public Guild findByPlayer(UUID player) {
        return findGuildByMember(player);
    }

    @Override
    public Guild findGuildByName(String name) {
        GuildEntity guildByName = jpaRepository.findGuildByName(name);
        if (guildByName == null) return null;
        return toDomain(guildByName);
    }

    @Override
    public Guild findGuildByLeader(UUID leaderID) {
        GuildEntity guild = jpaRepository.findGuildByLeader(leaderID);
        return guild != null ? toDomain(guild) : null;
    }

    @Override
    public Guild findGuildByMember(UUID memberID) {
        return jpaRepository.findGuildIdByMember(memberID)
                .map(this::getCachedOrLoad)
                .orElse(null);
    }

    /**
     * Même lecture que {@link #getById}, sur les mêmes entrées du cache. Le cache est manipulé
     * directement car un appel interne à {@link #getById} ne passe pas par le proxy Spring.
     */
    private Guild getCachedOrLoad(UUID id) {
        Guild cachedGuild = guildCache.get(id, Guild.class);
        if (cachedGuild != null) return cachedGuild;
        Guild guild = jpaRepository.findById(id).map(this::toDomainReplacingCachedChunks).orElse(null);
        if (guild != null) guildCache.put(id, guild);
        return guild;
    }

    @Override
    public GuildRole findMemberRole(UUID playerID) {
        return jpaRepository.findMemberRole(playerID);
    }

    @Override
    public Collection<Guild> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    /**
     * Supprime les chunks de la guilde, puis la guilde, et retire du cache ses chunks et l'appartenance
     * de ses membres.
     */
    @Override
    @CacheEvict(cacheNames = TerritoryCacheNames.GUILD, key = "#p0")
    public void deleteById(UUID id) {
        List<UUID> memberIds = jpaRepository.findMemberIds(id);
        List<ChunkCoord> chunkCoords = findChunkCoords(id);
        chunkJpaRepository.deleteAllByGuildId(id);
        jpaRepository.deleteById(id);
        memberIds.forEach(guildIdByMemberCache::evict);
        evictChunks(chunkCoords);
    }

    /**
     * Enregistre la guilde, sans ses chunks (écrits par {@link TerritoryChunkRepositoryImpl}). Elle
     * devient l'instance en cache : les chunks en cache qui pointaient vers une autre instance sont retirés.
     */
    @Override
    @CachePut(cacheNames = TerritoryCacheNames.GUILD, key = "#p0.id")
    public Guild save(Guild guild) {
        List<UUID> previousMemberIds = jpaRepository.findMemberIds(guild.getId());
        jpaRepository.save(GuildEntity.fromDomain(guild));
        evictMembership(previousMemberIds, guild);
        if (guildCache.get(guild.getId(), Guild.class) != guild) {
            evictChunks(guild.getChunks().stream().map(TerritoryChunk::getChunkCoord).toList());
        }
        return guild;
    }

    @Override
    public UUID idOf(Guild guild) {
        return guild.getId();
    }

    /**
     * Retire du cache l'appartenance des anciens et des nouveaux membres : couvre les joueurs qui
     * rejoignent, quittent ou sont exclus de la guilde.
     */
    private void evictMembership(List<UUID> previousMemberIds, Guild guild) {
        Stream.concat(previousMemberIds.stream(), guild.getMembers().stream().map(GuildMember::getPlayerID))
                .distinct()
                .forEach(guildIdByMemberCache::evict);
    }

    private Guild toDomain(GuildEntity entity) {
        return entity.toDomain(findChunkCoords(entity.getId()));
    }

    /**
     * Reconstitue une guilde destinée au cache : ses chunks déjà en cache pointent vers l'ancienne
     * instance et sont retirés.
     */
    private Guild toDomainReplacingCachedChunks(GuildEntity entity) {
        List<ChunkCoord> chunkCoords = findChunkCoords(entity.getId());
        evictChunks(chunkCoords);
        return entity.toDomain(chunkCoords);
    }

    private List<ChunkCoord> findChunkCoords(UUID guildId) {
        return chunkJpaRepository.findGuildChunks(guildId).stream()
                .map(chunk -> chunk.getChunkEntityId().toDomain())
                .toList();
    }

    /**
     * Retire du cache des chunks ceux du territoire : ils référencent l'instance du territoire qui
     * vient d'être remplacée ou supprimée.
     */
    private void evictChunks(Collection<ChunkCoord> chunkCoords) {
        chunkCoords.forEach(chunkCache::evict);
    }
}
