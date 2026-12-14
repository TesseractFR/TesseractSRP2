package onl.tesseract.srp.territory.adapter.serverside.repository;

import onl.tesseract.srp.territory.adapter.serverside.cache.TerritoryCacheNames;
import onl.tesseract.srp.territory.adapter.serverside.entity.GuildEntity;
import onl.tesseract.srp.territory.domain.model.guild.enums.GuildRole;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GuildJpaRepository extends JpaRepository<GuildEntity, UUID> {

    @Query("SELECT CASE WHEN COUNT(g) > 0 THEN true ELSE false END FROM GuildEntity g WHERE g.id IN :ids")
    boolean areChunksClaimed(@Param("ids") Collection<UUID> ids);

    @Query("SELECT g FROM GuildEntity g WHERE g.name = :name")
    GuildEntity findGuildByName(@Param("name") String name);

    @Query("SELECT g FROM GuildEntity g WHERE g.leaderId = :leaderId")
    GuildEntity findGuildByLeader(@Param("leaderId") UUID leaderId);

    @Query("SELECT g FROM GuildEntity g JOIN g.members m WHERE m.playerID = :memberId")
    GuildEntity findGuildByMember(@Param("memberId") UUID memberId);

    /**
     * Identifiant de la guilde d'un joueur, avec mise en cache (un joueur sans guilde est mis en cache aussi).
     */
    @Cacheable(cacheNames = TerritoryCacheNames.GUILD_ID_BY_MEMBER)
    @Query("SELECT g.id FROM GuildEntity g JOIN g.members m WHERE m.playerID = :memberId")
    Optional<UUID> findGuildIdByMember(@Param("memberId") UUID memberId);

    @Query("SELECT m.playerID FROM GuildEntity g JOIN g.members m WHERE g.id = :guildId")
    List<UUID> findMemberIds(@Param("guildId") UUID guildId);

    @Query("SELECT m.role FROM GuildEntity g JOIN g.members m WHERE m.playerID = :playerId")
    GuildRole findMemberRole(@Param("playerId") UUID playerId);

    @Override
    List<GuildEntity> findAll();

    @Override
    void deleteById(UUID id);

    @Override
    @Query("SELECT g FROM GuildEntity g WHERE g.id = :id")
    GuildEntity getById(UUID id);

    @Query("SELECT g FROM GuildEntity g WHERE g.id = :id")
    GuildEntity findByPlayer(UUID player);
}

