package onl.tesseract.srp.territory.adapter.serverside.repository;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.territory.adapter.serverside.cache.TerritoryCacheNames;
import onl.tesseract.srp.territory.adapter.serverside.entity.chunk.CampementChunkEntity;
import onl.tesseract.srp.territory.adapter.serverside.entity.chunk.ChunkEntityId;
import onl.tesseract.srp.territory.adapter.serverside.entity.chunk.GuildChunkEntity;
import onl.tesseract.srp.territory.adapter.serverside.entity.chunk.TerritoryChunkEntity;
import onl.tesseract.srp.territory.domain.model.TerritoryChunk;
import onl.tesseract.srp.territory.domain.model.campement.CampementChunk;
import onl.tesseract.srp.territory.domain.model.guild.GuildChunk;
import onl.tesseract.srp.territory.domain.port.serverside.TerritoryChunkRepository;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
public class TerritoryChunkRepositoryImpl implements TerritoryChunkRepository {

    private final TerritoryChunkJpaRepository jpaRepository;
    private final GuildRepositoryImpl guildRepository;
    private final CampementRepositoryImpl campementRepository;
    private final Cache chunkCache;

    public TerritoryChunkRepositoryImpl(TerritoryChunkJpaRepository jpaRepository,
                                        GuildRepositoryImpl guildRepository,
                                        CampementRepositoryImpl campementRepository,
                                        CacheManager cacheManager) {
        this.jpaRepository = jpaRepository;
        this.guildRepository = guildRepository;
        this.campementRepository = campementRepository;
        this.chunkCache = Objects.requireNonNull(cacheManager.getCache(TerritoryCacheNames.CHUNK));
    }

    /**
     * Lit un chunk par coordonnée, avec mise en cache sous sa {@link ChunkCoord}. Un chunk libre est
     * mis en cache aussi (valeur nulle). Partage les entrées placées par {@link #findAllByRange}.
     */
    @Override
    @Cacheable(cacheNames = TerritoryCacheNames.CHUNK)
    public TerritoryChunk getById(ChunkCoord id) {
        return jpaRepository.findById(ChunkEntityId.fromDomain(id))
                .flatMap(this::toDomain)
                .orElse(null);
    }

    /**
     * Charge les chunks de la zone en une requête et place chacun dans le cache, sous sa coordonnée :
     * les {@link #getById} suivants sur ces chunks ne touchent plus la base.
     */
    @Override
    public Collection<TerritoryChunk> findAllByRange(String world, int minX, int maxX, int minZ, int maxZ) {
        List<TerritoryChunk> territoryChunks = jpaRepository.findAllByRange(world, minX, maxX, minZ, maxZ).stream()
                .map(this::toDomain)
                .flatMap(Optional::stream)
                .toList();
        territoryChunks.forEach(territoryChunk -> chunkCache.put(territoryChunk.getChunkCoord(), territoryChunk));
        return territoryChunks;
    }

    /**
     * Enregistre un seul chunk, sans réécrire son territoire. Le territoire propriétaire est retiré
     * du cache, puisque sa liste de chunks a changé.
     */
    @Override
    @CachePut(cacheNames = TerritoryCacheNames.CHUNK, key = "#p0.chunkCoord")
    public TerritoryChunk save(TerritoryChunk territoryChunk) {
        jpaRepository.save(toEntity(territoryChunk));
        return territoryChunk;
    }

    /**
     * Supprime un seul chunk, sans réécrire son territoire. Le territoire propriétaire est retiré
     * du cache, puisque sa liste de chunks a changé.
     */
    @Override
    @CacheEvict(cacheNames = TerritoryCacheNames.CHUNK, key = "#p0.chunkCoord")
    public void delete(TerritoryChunk territoryChunk) {
        jpaRepository.deleteById(ChunkEntityId.fromDomain(territoryChunk.getChunkCoord()));
    }

    @Override
    public ChunkCoord idOf(TerritoryChunk territoryChunk) {
        return territoryChunk.getChunkCoord();
    }

    /**
     * Reconstitue le chunk avec son territoire, lu via le cache des guildes ou des campements.
     * Vide si le territoire n'existe plus.
     */
    private Optional<TerritoryChunk> toDomain(TerritoryChunkEntity entity) {
        ChunkCoord chunkCoord = entity.getChunkEntityId().toDomain();
        return switch (entity) {
            case GuildChunkEntity guildChunk -> Optional.ofNullable(guildRepository.getById(guildChunk.getGuildId()))
                    .map(guild -> new GuildChunk(chunkCoord, guild));
            case CampementChunkEntity campementChunk -> Optional.ofNullable(campementRepository.getById(campementChunk.getCampementId()))
                    .map(campement -> new CampementChunk(chunkCoord, campement));
            default -> Optional.empty();
        };
    }

    private TerritoryChunkEntity toEntity(TerritoryChunk territoryChunk) {
        ChunkEntityId chunkEntityId = ChunkEntityId.fromDomain(territoryChunk.getChunkCoord());
        return switch (territoryChunk) {
            case GuildChunk guildChunk -> new GuildChunkEntity(chunkEntityId, guildChunk.getOwner().getId());
            case CampementChunk campementChunk -> new CampementChunkEntity(chunkEntityId, campementChunk.getOwner().getId());
            default -> throw new IllegalArgumentException("Unknown chunk type: " + territoryChunk.getClass().getName());
        };
    }
}
