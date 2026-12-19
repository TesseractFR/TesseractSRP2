package onl.tesseract.srp.territory.adapter.serverside.repository;

import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.territory.adapter.serverside.entity.CampementEntity;
import onl.tesseract.srp.territory.domain.model.campement.Campement;
import onl.tesseract.srp.territory.domain.model.exception.CampementNotFoundException;
import onl.tesseract.srp.territory.domain.port.serverside.CampementRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Persistance des campements, avec un cache par identifiant (celui du propriétaire). Les campements en
 * cache sont partagés : toute modification doit être suivie d'un {@link #save}. Les chunks d'un campement
 * sont lus avec lui mais écrits par {@link TerritoryChunkRepositoryJpaAdapter}.
 */
@Component
public class CampementRepositoryJpaAdapter extends CachedRepositoryJpaAdapter<Campement, UUID, CampementEntity, UUID>
        implements CampementRepository {

    private final CampementJpaRepository campementJpaRepository;
    private final TerritoryChunkJpaRepository chunkJpaRepository;

    public CampementRepositoryJpaAdapter(CampementJpaRepository campementJpaRepository,
                                         TerritoryChunkJpaRepository chunkJpaRepository) {
        super(campementJpaRepository, AggregateCache.<UUID, Campement>builder("campement")
                .identifiedBy(Campement::getId)
                .maximumSize(500)
                .build());
        this.campementJpaRepository = campementJpaRepository;
        this.chunkJpaRepository = chunkJpaRepository;
    }

    /**
     * L'identifiant du campement est celui de son propriétaire : même lecture que {@link #findById}.
     */
    @Override
    public Campement findByPlayer(UUID player) {
        return findById(player).orElse(null);
    }

    /**
     * Lit tous les campements en base, mais rend les instances déjà en cache plutôt que d'en créer de nouvelles.
     */
    @Override
    public List<Campement> findAll() {
        return campementJpaRepository.findAll().stream()
                .map(this::findCachedOrBuild)
                .toList();
    }

    /**
     * Supprime les chunks du campement, puis le campement, et le retire du cache. Les chunks restés dans
     * le cache des chunks sont retirés à leur prochaine lecture, leur campement n'existant plus.
     */
    @Override
    public void deleteById(UUID id) {
        chunkJpaRepository.deleteAllByCampementId(id);
        super.deleteById(id);
    }

    @Override
    protected RuntimeException notFound(UUID id) {
        return new CampementNotFoundException(id);
    }

    @Override
    protected UUID toEntityId(UUID id) {
        return id;
    }

    /**
     * Reconstitue le campement avec les coordonnées de ses chunks.
     */
    @Override
    protected Campement toDomain(CampementEntity entity) {
        return entity.toDomain(findChunkCoords(entity.getId()));
    }

    @Override
    protected CampementEntity toEntity(Campement campement) {
        return CampementEntity.fromDomain(campement);
    }

    /**
     * Campement en cache pour cette entité, sinon reconstitué depuis l'entité et mis en cache.
     */
    private Campement findCachedOrBuild(CampementEntity entity) {
        return getCache().find(entity.getId(), id -> Optional.of(toDomain(entity)))
                .orElseGet(() -> toDomain(entity));
    }

    private List<ChunkCoord> findChunkCoords(UUID campementId) {
        return chunkJpaRepository.findCampementChunks(campementId).stream()
                .map(chunk -> chunk.getChunkEntityId().toDomain())
                .toList();
    }
}
