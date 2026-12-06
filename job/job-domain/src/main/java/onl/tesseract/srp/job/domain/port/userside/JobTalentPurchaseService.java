package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.event.JobTalentPurchasedEvent;
import onl.tesseract.srp.job.domain.model.exception.JobNotFoundException;
import onl.tesseract.srp.job.domain.model.exception.NotEnoughTalentPointsException;
import onl.tesseract.srp.job.domain.model.exception.TalentLockedException;
import onl.tesseract.srp.job.domain.model.exception.TalentMaxLevelReachedException;
import onl.tesseract.srp.job.domain.model.exception.TalentNotFoundException;
import onl.tesseract.srp.job.domain.model.talent.Talent;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;

import java.util.Objects;

/** Achat d'un niveau de talent par un joueur, avec les points de talent gagnés dans un métier. */
public class JobTalentPurchaseService {

    private final JobCatalogService jobCatalogService;
    private final JobPlayerProgressionRepository jobPlayerProgressionRepository;
    private final EventPublisher eventPublisher;

    public JobTalentPurchaseService(JobCatalogService jobCatalogService,
                                    JobPlayerProgressionRepository jobPlayerProgressionRepository,
                                    EventPublisher eventPublisher) {
        this.jobCatalogService = Objects.requireNonNull(jobCatalogService);
        this.jobPlayerProgressionRepository = Objects.requireNonNull(jobPlayerProgressionRepository);
        this.eventPublisher = Objects.requireNonNull(eventPublisher);
    }

    /**
     * Achète le prochain niveau d'un talent : son prix est retiré des points disponibles du joueur dans le métier,
     * la progression est enregistrée, puis {@link JobTalentPurchasedEvent} est publié. En cas de refus, rien n'est
     * enregistré ni publié.
     *
     * @param playerId   le joueur
     * @param jobName    le métier
     * @param talentName le talent
     * @throws JobNotFoundException           si le métier est inconnu
     * @throws TalentNotFoundException        si le métier ne définit pas ce talent
     * @throws TalentLockedException          si le talent a des parents et qu'aucun n'est acquis
     * @throws TalentMaxLevelReachedException si le talent est déjà à son niveau maximal
     * @throws NotEnoughTalentPointsException si les points disponibles ne couvrent pas le prix
     */
    public void purchaseTalent(PlayerId playerId, JobName jobName, TalentName talentName) {
        Talent talent = jobCatalogService.getJob(jobName)
                .talents()
                .findByName(talentName)
                .orElseThrow(() -> new TalentNotFoundException(jobName, talentName));
        PlayerJobProgression progression = jobPlayerProgressionRepository.getPlayerJobProgression(playerId, jobName);
        progression.purchaseTalent(talent);
        jobPlayerProgressionRepository.save(progression);
        eventPublisher.publish(new JobTalentPurchasedEvent(playerId, jobName, talentName,
                progression.getTalentLevel(talentName)));
    }
}
