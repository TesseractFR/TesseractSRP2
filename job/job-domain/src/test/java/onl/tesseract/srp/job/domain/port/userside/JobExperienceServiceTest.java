package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.JobExperience;
import onl.tesseract.srp.job.domain.model.JobLevel;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.JobProgressionCurve;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.Sources;
import onl.tesseract.srp.job.domain.model.event.JobLevelUpEvent;
import onl.tesseract.srp.job.domain.model.exception.InvalidJobConfigurationException;
import onl.tesseract.srp.job.domain.model.exception.JobNotFoundException;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.model.talent.Talents;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;
import onl.tesseract.srp.job.domain.port.serverside.JobProgressionCurveRepository;
import onl.tesseract.srp.job.domain.port.serverside.JobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class JobExperienceServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("6d677ae7-3bc4-396f-872a-777fca8f354d"));
    private static final JobName JOB_NAME = new JobName("mineur");
    private static final Job JOB = new Job(JOB_NAME, new Job.JobDisplayName("Mineur"),
            List.of(), Talents.of(List.of()), new Sources(Map.of()));
    /** Passer du niveau n au niveau n+1 coûte 100 × n ; niveau maximal 4. */
    private static final JobProgressionCurve CURVE = new JobProgressionCurve(new JobLevel(4), Map.of(
            new JobLevel(2), new JobExperience(100),
            new JobLevel(3), new JobExperience(200),
            new JobLevel(4), new JobExperience(300)));

    private JobProgressionCurveRepository curveRepository;
    private JobPlayerProgressionRepository progressionRepository;
    private EventPublisher eventPublisher;
    private JobExperienceService service;

    @BeforeEach
    void setUp() {
        JobRepository jobRepository = mock(JobRepository.class);
        when(jobRepository.findAll()).thenReturn(List.of(JOB));
        curveRepository = mock(JobProgressionCurveRepository.class);
        when(curveRepository.getCurve()).thenReturn(CURVE);
        progressionRepository = mock(JobPlayerProgressionRepository.class);
        eventPublisher = mock(EventPublisher.class);
        service = new JobExperienceService(new JobCatalogService(jobRepository), curveRepository,
                progressionRepository, eventPublisher);
    }

    private PlayerJobProgression storedProgression(int level, long experience) {
        PlayerJobProgression progression = new PlayerJobProgression(PLAYER, JOB_NAME, new JobLevel(level),
                new JobExperience(experience), new TalentPoints(level), Map.of());
        when(progressionRepository.getPlayerJobProgression(PLAYER, JOB_NAME)).thenReturn(progression);
        return progression;
    }

    @Test
    void addExperience_savesWithoutPublishingWhenNoLevelIsGained() {
        // given
        PlayerJobProgression progression = storedProgression(1, 40);

        // when
        service.addExperience(PLAYER, JOB_NAME, new JobExperience(59));

        // then
        assertEquals(new JobExperience(99), progression.getExperience());
        assertEquals(JobLevel.FIRST, progression.getLevel());
        verify(progressionRepository).save(progression);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void addExperience_publishesLevelUpEventAfterSaving() {
        // given
        PlayerJobProgression progression = storedProgression(1, 40);

        // when
        service.addExperience(PLAYER, JOB_NAME, new JobExperience(60));

        // then
        assertEquals(new JobLevel(2), progression.getLevel());
        assertEquals(new TalentPoints(2), progression.getAvailableTalentPoints());
        InOrder inOrder = inOrder(progressionRepository, eventPublisher);
        inOrder.verify(progressionRepository).save(progression);
        inOrder.verify(eventPublisher).publish(new JobLevelUpEvent(PLAYER, JOB_NAME, new JobLevel(2)));
        verifyNoMoreInteractions(eventPublisher);
    }

    @Test
    void addExperience_publishesOneEventPerLevelGainedInIncreasingOrder() {
        // given
        storedProgression(1, 0);

        // when
        service.addExperience(PLAYER, JOB_NAME, new JobExperience(100 + 200 + 50));

        // then
        InOrder inOrder = inOrder(eventPublisher);
        inOrder.verify(eventPublisher).publish(new JobLevelUpEvent(PLAYER, JOB_NAME, new JobLevel(2)));
        inOrder.verify(eventPublisher).publish(new JobLevelUpEvent(PLAYER, JOB_NAME, new JobLevel(3)));
        verifyNoMoreInteractions(eventPublisher);
    }

    @Test
    void addExperience_savesWithoutPublishingAtMaxLevel() {
        // given
        PlayerJobProgression progression = storedProgression(4, 0);

        // when
        service.addExperience(PLAYER, JOB_NAME, new JobExperience(10_000));

        // then
        assertEquals(new JobLevel(4), progression.getLevel());
        assertEquals(JobExperience.NONE, progression.getExperience());
        verify(progressionRepository).save(progression);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void addExperience_throwsWhenJobIsUnknown() {
        // given
        JobName unknownJob = new JobName("boulanger");

        // when / then
        assertThrows(JobNotFoundException.class,
                () -> service.addExperience(PLAYER, unknownJob, new JobExperience(10)));
        verifyNoInteractions(curveRepository, progressionRepository, eventPublisher);
    }

    @Test
    void addExperience_throwsWhenCurveIsInvalid() {
        // given
        when(curveRepository.getCurve()).thenThrow(new InvalidJobConfigurationException("courbe absente"));

        // when / then
        assertThrows(InvalidJobConfigurationException.class,
                () -> service.addExperience(PLAYER, JOB_NAME, new JobExperience(10)));
        verifyNoInteractions(progressionRepository, eventPublisher);
    }

    @Test
    void addExperience_doesNotPublishWhenSavingFails() {
        // given
        PlayerJobProgression progression = storedProgression(1, 0);
        doThrow(new IllegalStateException("base indisponible")).when(progressionRepository).save(progression);

        // when / then
        assertThrows(IllegalStateException.class,
                () -> service.addExperience(PLAYER, JOB_NAME, new JobExperience(100)));
        verifyNoInteractions(eventPublisher);
    }
}
