package onl.tesseract.srp.territory.adapter.serverside.repository;

import lombok.NonNull;
import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.territory.adapter.serverside.entity.chunk.CampementChunkEntity;
import onl.tesseract.srp.territory.adapter.serverside.entity.chunk.ChunkEntityId;
import onl.tesseract.srp.territory.adapter.serverside.entity.chunk.GuildChunkEntity;
import onl.tesseract.srp.territory.adapter.serverside.entity.chunk.TerritoryChunkEntity;
import onl.tesseract.srp.territory.adapter.serverside.repository.ChunkOwnership.OwnerType;
import onl.tesseract.srp.territory.domain.model.TerritoryChunk;
import onl.tesseract.srp.territory.domain.model.campement.CampementChunk;
import onl.tesseract.srp.territory.domain.model.exception.TerritoryChunkNotFoundException;
import onl.tesseract.srp.territory.domain.model.guild.GuildChunk;
import onl.tesseract.srp.territory.domain.port.serverside.TerritoryChunkRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Persistance des chunks revendiqués. Le cache associe chaque coordonnée à son propriétaire
 * ({@link ChunkOwnership}), ou à l'absence de propriétaire pour un chunk libre. Le territoire est
 * ensuite lu dans le cache des guildes ou des campements.
 */
@Component
public class TerritoryChunkRepositoryJpaAdapter implements TerritoryChunkRepository {

    private final TerritoryChunkJpaRepository jpaRepository;
    private final GuildRepositoryJpaAdapter guildRepository;
    private final CampementRepositoryJpaAdapter campementRepository;
    private final AggregateCache<ChunkCoord, ChunkOwnership> cache;

    public TerritoryChunkRepositoryJpaAdapter(TerritoryChunkJpaRepository jpaRepository,
                                       GuildRepositoryJpaAdapter guildRepository,
                                       CampementRepositoryJpaAdapter campementRepository) {
        this.jpaRepository = jpaRepository;
        this.guildRepository = guildRepository;
        this.campementRepository = campementRepository;
        this.cache = AggregateCache.<ChunkCoord, ChunkOwnership>builder("territoryChunk")
                .identifiedBy(ChunkOwnership::chunkCoord)
                .maximumSize(20_000)
                .build();
    }

    /**
     * Lit un chunk par coordonnée. Un chunk libre est mis en cache aussi.
     *
     * @return le chunk, vide s'il est libre ou si son territoire n'existe plus
     */
    @Override
    public Optional<TerritoryChunk> findById(@NonNull ChunkCoord id) {
        return cache.find(id, chunkCoord -> jpaRepository.findById(ChunkEntityId.fromDomain(chunkCoord))
                        .flatMap(this::toOwnership))
                .flatMap(this::toDomain);
    }

    /**
     * @throws TerritoryChunkNotFoundException si le chunk est libre
     */
    @Override
    public TerritoryChunk getById(@NonNull ChunkCoord id) {
        return findById(id).orElseThrow(() -> new TerritoryChunkNotFoundException(id));
    }

    /**
     * Lit les chunks revendiqués d'une zone. Si toutes les coordonnées de la zone sont en cache, aucune
     * requête n'est faite ; sinon la zone est relue en une requête et ses chunks libres sont mis en cache.
     */
    @Override
    public Collection<TerritoryChunk> findAllByRange(String world, int minX, int maxX, int minZ, int maxZ) {
        return cache.findAll(coordinatesInRange(world, minX, maxX, minZ, maxZ),
                        missingCoords -> loadOwnershipsInRange(world, minX, maxX, minZ, maxZ, missingCoords))
                .stream()
                .map(this::toDomain)
                .flatMap(Optional::stream)
                .toList();
    }

    /**
     * Enregistre un seul chunk, sans réécrire son territoire.
     */
    @Override
    public TerritoryChunk save(@NonNull TerritoryChunk territoryChunk) {
        jpaRepository.save(toEntity(territoryChunk));
        cache.put(toOwnership(territoryChunk));
        return territoryChunk;
    }

    /**
     * Supprime un seul chunk, sans réécrire son territoire.
     */
    @Override
    public void deleteById(@NonNull ChunkCoord id) {
        jpaRepository.deleteById(ChunkEntityId.fromDomain(id));
        cache.evict(id);
    }

    private List<ChunkOwnership> loadOwnershipsInRange(String world, int minX, int maxX, int minZ, int maxZ,
                                                       Collection<ChunkCoord> missingCoords) {
        Set<ChunkCoord> requestedCoords = Set.copyOf(missingCoords);
        return jpaRepository.findAllByRange(world, minX, maxX, minZ, maxZ).stream()
                .map(this::toOwnership)
                .flatMap(Optional::stream)
                .filter(ownership -> requestedCoords.contains(ownership.chunkCoord()))
                .toList();
    }

    private static List<ChunkCoord> coordinatesInRange(String world, int minX, int maxX, int minZ, int maxZ) {
        List<ChunkCoord> coordinates = new ArrayList<>();
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                coordinates.add(new ChunkCoord(x, z, world));
            }
        }
        return coordinates;
    }

    /**
     * Reconstitue le chunk avec son territoire, lu dans le cache des guildes ou des campements. Si le
     * territoire n'existe plus, le chunk est retiré du cache pour être relu en base.
     */
    private Optional<TerritoryChunk> toDomain(ChunkOwnership ownership) {
        ChunkCoord chunkCoord = ownership.chunkCoord();
        Optional<TerritoryChunk> territoryChunk = switch (ownership.ownerType()) {
            case GUILD -> guildRepository.findById(ownership.ownerId())
                    .map(guild -> new GuildChunk(chunkCoord, guild));
            case CAMPEMENT -> campementRepository.findById(ownership.ownerId())
                    .map(campement -> new CampementChunk(chunkCoord, campement));
        };
        if (territoryChunk.isEmpty()) {
            cache.evict(chunkCoord);
        }
        return territoryChunk;
    }

    private Optional<ChunkOwnership> toOwnership(TerritoryChunkEntity entity) {
        ChunkCoord chunkCoord = entity.getChunkEntityId().toDomain();
        return switch (entity) {
            case GuildChunkEntity guildChunk ->
                    Optional.of(new ChunkOwnership(chunkCoord, OwnerType.GUILD, guildChunk.getGuildId()));
            case CampementChunkEntity campementChunk ->
                    Optional.of(new ChunkOwnership(chunkCoord, OwnerType.CAMPEMENT, campementChunk.getCampementId()));
            default -> Optional.empty();
        };
    }

    private ChunkOwnership toOwnership(TerritoryChunk territoryChunk) {
        return switch (territoryChunk) {
            case GuildChunk guildChunk ->
                    new ChunkOwnership(guildChunk.getChunkCoord(), OwnerType.GUILD, guildChunk.getOwner().getId());
            case CampementChunk campementChunk ->
                    new ChunkOwnership(campementChunk.getChunkCoord(), OwnerType.CAMPEMENT, campementChunk.getOwner().getId());
            default -> throw new IllegalArgumentException("Unknown chunk type: " + territoryChunk.getClass().getName());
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
