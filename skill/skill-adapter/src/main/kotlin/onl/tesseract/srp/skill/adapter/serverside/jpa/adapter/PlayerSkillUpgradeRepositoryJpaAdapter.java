package onl.tesseract.srp.skill.adapter.serverside.jpa.adapter;

import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.skill.adapter.serverside.jpa.entity.PlayerSkillEmbeddable;
import onl.tesseract.srp.skill.adapter.serverside.jpa.entity.PlayerSkillUpgradeEntity;
import onl.tesseract.srp.skill.adapter.serverside.jpa.repository.PlayerSkillUpgradeJpaRepository;
import onl.tesseract.srp.skill.domain.model.exception.PlayerSkillUpgradeNotFoundException;
import onl.tesseract.srp.skill.domain.model.skill.PlayerSkillUpgrade;
import onl.tesseract.srp.skill.domain.model.skill.PlayerSkillUpgradeId;
import onl.tesseract.srp.skill.domain.model.skill.SkillName;
import onl.tesseract.srp.skill.domain.port.serverside.PlayerSkillUpgradeRepository;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Persistance JPA des améliorations des joueurs dans leurs skills, avec un cache par couple (joueur, skill).
 */
@Component
public class PlayerSkillUpgradeRepositoryJpaAdapter
        extends CachedRepositoryJpaAdapter<PlayerSkillUpgrade, PlayerSkillUpgradeId,
        PlayerSkillUpgradeEntity, PlayerSkillEmbeddable>
        implements PlayerSkillUpgradeRepository {

    public PlayerSkillUpgradeRepositoryJpaAdapter(PlayerSkillUpgradeJpaRepository jpaRepository) {
        super(jpaRepository, AggregateCache.<PlayerSkillUpgradeId, PlayerSkillUpgrade>builder("playerSkillUpgrade")
                .identifiedBy(PlayerSkillUpgrade::id)
                .maximumSize(5_000)
                .expireAfterAccess(Duration.ofHours(1))
                .build());
    }

    @Override
    protected RuntimeException notFound(PlayerSkillUpgradeId id) {
        return new PlayerSkillUpgradeNotFoundException(id);
    }

    @Override
    protected PlayerSkillEmbeddable toEntityId(PlayerSkillUpgradeId id) {
        return new PlayerSkillEmbeddable(id.playerId().value(), id.skillName().value());
    }

    /**
     * Une qualité enregistrée hors des bornes connues est ramenée à la plus proche.
     */
    @Override
    protected PlayerSkillUpgrade toDomain(PlayerSkillUpgradeEntity entity) {
        PlayerSkillUpgradeId id = new PlayerSkillUpgradeId(new PlayerId(entity.getKey().getPlayerUuid()),
                new SkillName(entity.getKey().getSkillName()));
        int ordinal = Math.clamp(entity.getMaxIngredientQuality(), 0, Quality.values().length - 1);
        return new PlayerSkillUpgrade(id, Quality.values()[ordinal]);
    }

    @Override
    protected PlayerSkillUpgradeEntity toEntity(PlayerSkillUpgrade upgrade) {
        return new PlayerSkillUpgradeEntity(toEntityId(upgrade.id()), upgrade.maximumIngredientQuality().ordinal());
    }
}
