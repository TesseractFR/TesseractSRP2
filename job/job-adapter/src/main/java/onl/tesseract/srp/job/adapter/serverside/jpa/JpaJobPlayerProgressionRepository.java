package onl.tesseract.srp.job.adapter.serverside.jpa;

import onl.tesseract.srp.job.adapter.serverside.jpa.entity.JobPlayerProgressionEntityKey;
import onl.tesseract.srp.job.adapter.serverside.jpa.repository.JobPlayerProgressionJpaRepository;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;

/**
 * Persiste la progression des joueurs dans les tables {@code t_job_player_progression} et
 * {@code t_job_player_talent_progressions}, avec un cache {@value #CACHE_NAME}.
 * <p>
 * La progression est un objet modifiable : le cache garde sa propre copie, et chaque lecture en renvoie une
 * nouvelle. Une progression modifiée mais non enregistrée (refus, échec de l'écriture) ne touche donc pas le cache.
 */
@Component
public class JpaJobPlayerProgressionRepository implements JobPlayerProgressionRepository {

    static final String CACHE_NAME = "playerJobProgression";

    private final JobPlayerProgressionJpaRepository jobPlayerProgressionJpaRepository;
    private final Cache cache;

    public JpaJobPlayerProgressionRepository(JobPlayerProgressionJpaRepository jobPlayerProgressionJpaRepository,
                                             CacheManager cacheManager) {
        this.jobPlayerProgressionJpaRepository = jobPlayerProgressionJpaRepository;
        this.cache = Optional.ofNullable(cacheManager.getCache(CACHE_NAME))
                .orElseThrow(() -> new IllegalStateException("Cache " + CACHE_NAME + " introuvable"));
    }

    @Override
    public PlayerJobProgression getPlayerJobProgression(PlayerId player, JobName jobName) {
        PlayerJobProgression cached = cache.get(new ProgressionKey(player, jobName), () -> load(player, jobName));
        return JobPlayerProgressionMapper.copyOf(Objects.requireNonNull(cached));
    }

    /**
     * Enregistre la progression, puis la met en cache. Pas de {@code @Transactional} ici : l'écriture de Spring
     * Data est validée à son retour, avant la mise en cache ; une écriture qui échoue laisse le cache intact.
     */
    @Override
    public void save(PlayerJobProgression progression) {
        jobPlayerProgressionJpaRepository.save(JobPlayerProgressionMapper.toEntity(progression));
        cache.put(new ProgressionKey(progression.getPlayerId(), progression.getJobName()),
                JobPlayerProgressionMapper.copyOf(progression));
    }

    private PlayerJobProgression load(PlayerId player, JobName jobName) {
        return jobPlayerProgressionJpaRepository.findById(new JobPlayerProgressionEntityKey(player.value(), jobName.value()))
                .map(JobPlayerProgressionMapper::toDomain)
                .orElseGet(() -> PlayerJobProgression.start(player, jobName));
    }

    private record ProgressionKey(PlayerId player, JobName jobName) {
    }
}
