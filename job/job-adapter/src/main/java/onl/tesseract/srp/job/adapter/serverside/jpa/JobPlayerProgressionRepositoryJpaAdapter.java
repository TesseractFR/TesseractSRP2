package onl.tesseract.srp.job.adapter.serverside.jpa;

import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.job.adapter.serverside.jpa.entity.JobPlayerProgressionEntity;
import onl.tesseract.srp.job.adapter.serverside.jpa.entity.JobPlayerProgressionEntityKey;
import onl.tesseract.srp.job.adapter.serverside.jpa.repository.JobPlayerProgressionJpaRepository;
import onl.tesseract.srp.job.domain.model.exception.PlayerJobProgressionNotFoundException;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgressionId;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Persistance JPA de la progression des joueurs dans les métiers, avec un cache par couple (joueur, métier).
 * Les progressions en cache sont partagées : toute modification doit être suivie d'un {@link #save}.
 */
@Component
public class JobPlayerProgressionRepositoryJpaAdapter
        extends CachedRepositoryJpaAdapter<PlayerJobProgression, PlayerJobProgressionId,
        JobPlayerProgressionEntity, JobPlayerProgressionEntityKey>
        implements JobPlayerProgressionRepository {

    public JobPlayerProgressionRepositoryJpaAdapter(JobPlayerProgressionJpaRepository jpaRepository) {
        super(jpaRepository, AggregateCache.<PlayerJobProgressionId, PlayerJobProgression>builder("playerJobProgression")
                .identifiedBy(PlayerJobProgression::getId)
                .maximumSize(5_000)
                .expireAfterAccess(Duration.ofHours(1))
                .build());
    }

    @Override
    protected RuntimeException notFound(PlayerJobProgressionId id) {
        return new PlayerJobProgressionNotFoundException(id);
    }

    @Override
    protected JobPlayerProgressionEntityKey toEntityId(PlayerJobProgressionId id) {
        return new JobPlayerProgressionEntityKey(id.playerId().value(), id.jobName().value());
    }

    @Override
    protected PlayerJobProgression toDomain(JobPlayerProgressionEntity entity) {
        return JobPlayerProgressionMapper.toDomain(entity);
    }

    @Override
    protected JobPlayerProgressionEntity toEntity(PlayerJobProgression progression) {
        return JobPlayerProgressionMapper.toEntity(progression);
    }
}
