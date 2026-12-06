package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.job.domain.model.JobExperience;
import onl.tesseract.srp.job.domain.model.JobLevel;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.JobProgressionCurve;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.event.JobLevelUpEvent;
import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import onl.tesseract.srp.job.domain.model.exception.JobNotFoundException;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;
import onl.tesseract.srp.job.domain.port.serverside.JobProgressionCurveRepository;

import java.util.Objects;

/** Gain d'expérience d'un joueur dans un métier, et passage des niveaux qui en découle. */
public class JobExperienceService {

    private final JobCatalogService jobCatalogService;
    private final JobProgressionCurveRepository jobProgressionCurveRepository;
    private final JobPlayerProgressionRepository jobPlayerProgressionRepository;
    private final EventPublisher eventPublisher;

    public JobExperienceService(JobCatalogService jobCatalogService,
                                JobProgressionCurveRepository jobProgressionCurveRepository,
                                JobPlayerProgressionRepository jobPlayerProgressionRepository,
                                EventPublisher eventPublisher) {
        this.jobCatalogService = Objects.requireNonNull(jobCatalogService);
        this.jobProgressionCurveRepository = Objects.requireNonNull(jobProgressionCurveRepository);
        this.jobPlayerProgressionRepository = Objects.requireNonNull(jobPlayerProgressionRepository);
        this.eventPublisher = Objects.requireNonNull(eventPublisher);
    }

    /**
     * Ajoute de l'expérience au joueur dans un métier, selon la courbe de progression commune à tous les métiers :
     * chaque niveau passé rapporte 1 point de talent. La progression est enregistrée à chaque gain, puis un
     * {@link JobLevelUpEvent} est publié pour chaque niveau atteint, dans l'ordre croissant.
     *
     * @param playerId le joueur
     * @param jobName  le métier
     * @param gained   l'expérience gagnée
     * @throws JobNotFoundException             si le métier est inconnu ; rien n'est alors enregistré ni publié
     * @throws InvalidJobConfigurationException si la courbe de progression est absente ou mal configurée ; rien
     *                                          n'est alors enregistré ni publié
     */
    public void addExperience(PlayerId playerId, JobName jobName, JobExperience gained) {
        jobCatalogService.getJob(jobName);
        JobProgressionCurve curve = jobProgressionCurveRepository.getCurve();
        PlayerJobProgression progression = jobPlayerProgressionRepository.getPlayerJobProgression(playerId, jobName);
        JobLevel levelBefore = progression.getLevel();
        int levelsGained = progression.addExperience(gained, curve);
        jobPlayerProgressionRepository.save(progression);
        for (int levelGained = 1; levelGained <= levelsGained; levelGained++) {
            eventPublisher.publish(new JobLevelUpEvent(playerId, jobName, new JobLevel(levelBefore.value() + levelGained)));
        }
    }
}
