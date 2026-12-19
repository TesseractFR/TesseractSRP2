package onl.tesseract.srp.player.adapter.serverside.jpa;

import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.adapter.serverside.jpa.entity.SrpPlayerEntity;
import onl.tesseract.srp.player.adapter.serverside.jpa.repository.SrpPlayerJpaRepository;
import onl.tesseract.srp.player.domain.model.SrpPlayer;
import onl.tesseract.srp.player.domain.model.exception.PlayerNotFoundException;
import onl.tesseract.srp.player.domain.port.serverside.PlayerRepository;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

/**
 * Persistance JPA du profil SRP des joueurs, avec un cache par joueur. Les profils en cache sont
 * partagés : toute modification doit être suivie d'un {@link #save}.
 */
@Component
public class PlayerRepositoryJpaAdapter extends CachedRepositoryJpaAdapter<SrpPlayer, PlayerId, SrpPlayerEntity, UUID>
        implements PlayerRepository {

    public PlayerRepositoryJpaAdapter(SrpPlayerJpaRepository jpaRepository) {
        super(jpaRepository, AggregateCache.<PlayerId, SrpPlayer>builder("srpPlayer")
                .identifiedBy(SrpPlayer::getUniqueId)
                .maximumSize(1_000)
                .expireAfterAccess(Duration.ofHours(1))
                .build());
    }

    @Override
    protected RuntimeException notFound(PlayerId id) {
        return new PlayerNotFoundException(id);
    }

    @Override
    protected UUID toEntityId(PlayerId id) {
        return id.value();
    }

    @Override
    protected SrpPlayer toDomain(SrpPlayerEntity entity) {
        return entity.toDomain();
    }

    @Override
    protected SrpPlayerEntity toEntity(SrpPlayer player) {
        return SrpPlayerEntity.fromDomain(player);
    }
}
