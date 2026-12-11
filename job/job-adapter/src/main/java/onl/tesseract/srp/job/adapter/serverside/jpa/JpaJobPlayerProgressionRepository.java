package onl.tesseract.srp.job.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.adapter.serverside.jpa.entity.JobPlayerProgressionEntityKey;
import onl.tesseract.srp.job.adapter.serverside.jpa.repository.JobPlayerProgressionJpaRepository;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgression;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

@Component
public class JpaJobPlayerProgressionRepository implements JobPlayerProgressionRepository {

    private final JobPlayerProgressionJpaRepository jobPlayerProgressionJpaRepository;

    public JpaJobPlayerProgressionRepository(JobPlayerProgressionJpaRepository jobPlayerProgressionJpaRepository) {
        this.jobPlayerProgressionJpaRepository = jobPlayerProgressionJpaRepository;
    }

    @Override
    @Cacheable(cacheNames = "playerJobProgression")
    public PlayerJobProgression getPlayerJobProgression(PlayerId player, JobName jobName) {
        return jobPlayerProgressionJpaRepository.findById(new JobPlayerProgressionEntityKey(player.value(), jobName.value()))
                .map(JobPlayerProgressionMapper::toDomain)
                .orElseGet(() -> new PlayerJobProgression(jobName));
    }

    /**
     * Enregistre la progression puis retire du cache l'entrée lue par {@link #getPlayerJobProgression},
     * dont la clé par défaut est le couple (joueur, métier).
     */
    @Override
    @CachePut(cacheNames = "playerJobProgression",
            key = "new org.springframework.cache.interceptor.SimpleKey(#p0, #p1.jobName)")
    public void save(PlayerId player, PlayerJobProgression progression) {
        jobPlayerProgressionJpaRepository.save(JobPlayerProgressionMapper.toEntity(player, progression));
    }
}
