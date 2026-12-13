package onl.tesseract.srp.territory.adapter.serverside.repository;

import onl.tesseract.srp.territory.adapter.serverside.entity.chunk.CampementChunkEntity;
import onl.tesseract.srp.territory.adapter.serverside.entity.chunk.ChunkEntityId;
import onl.tesseract.srp.territory.adapter.serverside.entity.chunk.GuildChunkEntity;
import onl.tesseract.srp.territory.adapter.serverside.entity.chunk.TerritoryChunkEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TerritoryChunkJpaRepository extends JpaRepository<TerritoryChunkEntity, ChunkEntityId> {

    /**
     * Lit un chunk par coordonnée, avec mise en cache (un chunk libre est mis en cache aussi).
     */
    @Override
    Optional<TerritoryChunkEntity> findById(ChunkEntityId id);

    /**
     * Enregistre un chunk et retire sa coordonnée du cache.
     */
    @Override
    <S extends TerritoryChunkEntity> S save(S entity);

    /**
     * Supprime un chunk et retire sa coordonnée du cache.
     */
    @Override
    void deleteById(ChunkEntityId id);

    @Query("SELECT t FROM TerritoryChunkEntity t WHERE t.chunkEntityId.world = :world AND t.chunkEntityId.x BETWEEN :minX AND :maxX AND t.chunkEntityId.z BETWEEN :minZ AND :maxZ")
    Collection<TerritoryChunkEntity> findAllByRange(@Param("world") String world, @Param("minX") int minX, @Param("maxX") int maxX, @Param("minZ") int minZ, @Param("maxZ") int maxZ);

    @Query("SELECT c FROM GuildChunkEntity c WHERE c.guildId = :guildId")
    List<GuildChunkEntity> findGuildChunks(@Param("guildId") UUID guildId);

    @Query("SELECT c FROM CampementChunkEntity c WHERE c.campementId = :campementId")
    List<CampementChunkEntity> findCampementChunks(@Param("campementId") UUID campementId);

    /**
     * Supprime en une requête tous les chunks d'une guilde. Les coordonnées supprimées ne sont pas
     * connues ici : tout le cache des chunks est vidé.
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM GuildChunkEntity c WHERE c.guildId = :guildId")
    void deleteAllByGuildId(@Param("guildId") UUID guildId);

    /**
     * Supprime en une requête tous les chunks d'un campement. Les coordonnées supprimées ne sont pas
     * connues ici : tout le cache des chunks est vidé.
     */
    @Transactional
    @Modifying
    @Query("DELETE FROM CampementChunkEntity c WHERE c.campementId = :campementId")
    void deleteAllByCampementId(@Param("campementId") UUID campementId);
}
