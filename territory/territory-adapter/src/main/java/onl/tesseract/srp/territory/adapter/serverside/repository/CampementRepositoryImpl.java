package onl.tesseract.srp.territory.adapter.serverside.repository;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.territory.adapter.serverside.cache.TerritoryCacheNames;
import onl.tesseract.srp.territory.adapter.serverside.entity.CampementEntity;
import onl.tesseract.srp.territory.adapter.serverside.entity.chunk.CampementChunkEntity;
import onl.tesseract.srp.territory.domain.model.TerritoryChunk;
import onl.tesseract.srp.territory.domain.model.campement.Campement;
import onl.tesseract.srp.territory.domain.port.serverside.CampementRepository;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Component
public class CampementRepositoryImpl implements CampementRepository {

    private final CampementJpaRepository jpaRepository;
    private final TerritoryChunkJpaRepository chunkJpaRepository;
    private final Cache campementCache;
    private final Cache chunkCache;

    public CampementRepositoryImpl(CampementJpaRepository jpaRepository,
                                   TerritoryChunkJpaRepository chunkJpaRepository,
                                   CacheManager cacheManager) {
        this.jpaRepository = jpaRepository;
        this.chunkJpaRepository = chunkJpaRepository;
        this.campementCache = Objects.requireNonNull(cacheManager.getCache(TerritoryCacheNames.CAMPEMENT));
        this.chunkCache = Objects.requireNonNull(cacheManager.getCache(TerritoryCacheNames.CHUNK));
    }

    /**
     * Exécuté seulement si le campement n'est pas en cache : la nouvelle instance remplace l'ancienne,
     * donc les chunks en cache qui pointent vers l'ancienne sont retirés.
     */
    @Override
    @Cacheable(cacheNames = TerritoryCacheNames.CAMPEMENT, unless = "#result == null")
    public Campement getById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomainReplacingCachedChunks).orElse(null);
    }

    /**
     * L'identifiant du campement est celui de son propriétaire : même cache que {@link #getById}.
     */
    @Override
    @Cacheable(cacheNames = TerritoryCacheNames.CAMPEMENT, unless = "#result == null")
    public Campement findByPlayer(UUID player) {
        return jpaRepository.findById(player).map(this::toDomainReplacingCachedChunks).orElse(null);
    }

    /**
     * Supprime les chunks du campement, puis le campement, et retire ses chunks du cache.
     */
    @Override
    @CacheEvict(cacheNames = TerritoryCacheNames.CAMPEMENT, key = "#p0")
    public void deleteById(UUID id) {
        List<ChunkCoord> chunkCoords = findChunkCoords(id);
        chunkJpaRepository.deleteAllByCampementId(id);
        jpaRepository.deleteById(id);
        evictChunks(chunkCoords);
    }

    @Override
    public List<Campement> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    /**
     * Enregistre le campement, sans ses chunks (écrits par {@link TerritoryChunkRepositoryImpl}). Il
     * devient l'instance en cache : les chunks en cache qui pointaient vers une autre instance sont retirés.
     */
    @Override
    @CachePut(cacheNames = TerritoryCacheNames.CAMPEMENT, key = "#p0.id")
    public Campement save(Campement campement) {
        jpaRepository.save(CampementEntity.fromDomain(campement));
        if (campementCache.get(campement.getId(), Campement.class) != campement) {
            evictChunks(campement.getChunks().stream().map(TerritoryChunk::getChunkCoord).toList());
        }
        return campement;
    }

    @Override
    public UUID idOf(Campement campement) {
        return campement.getOwnerID();
    }

    private Campement toDomain(CampementEntity entity) {
        return entity.toDomain(findChunkCoords(entity.getId()));
    }

    /**
     * Reconstitue un campement destiné au cache : ses chunks déjà en cache pointent vers l'ancienne
     * instance et sont retirés.
     */
    private Campement toDomainReplacingCachedChunks(CampementEntity entity) {
        List<ChunkCoord> chunkCoords = findChunkCoords(entity.getId());
        evictChunks(chunkCoords);
        return entity.toDomain(chunkCoords);
    }

    private List<ChunkCoord> findChunkCoords(UUID campementId) {
        return chunkJpaRepository.findCampementChunks(campementId).stream()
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
