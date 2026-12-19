package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.progression.ExperienceCurve;
import onl.tesseract.srp.job.domain.model.progression.JobExperienceProgress;
import onl.tesseract.srp.job.domain.model.progression.JobLevel;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.progression.PlayerJobProgressionId;
import onl.tesseract.srp.job.domain.model.progression.XPAmount;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.port.serverside.ExperienceCurveRepository;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JobExperienceServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.randomUUID());
    private static final JobName MINER = new JobName("mineur");
    private static final ExperienceCurve CURVE = new ExperienceCurve(List.of(new XPAmount(100), new XPAmount(200)));

    private JobPlayerProgressionRepository jobPlayerProgressionRepository;
    private JobExperienceService service;

    @BeforeEach
    void setUp() {
        jobPlayerProgressionRepository = mock(JobPlayerProgressionRepository.class);
        ExperienceCurveRepository experienceCurveRepository = mock(ExperienceCurveRepository.class);
        when(experienceCurveRepository.getExperienceCurve()).thenReturn(CURVE);
        when(jobPlayerProgressionRepository.findById(new PlayerJobProgressionId(PLAYER, MINER)))
                .thenReturn(Optional.of(new PlayerJobProgression(PLAYER, MINER)));
        service = new JobExperienceService(jobPlayerProgressionRepository, experienceCurveRepository);
    }

    @Test
    void gainExperience_savesProgressionWithAddedExperience() {
        // when
        int levelsGained = service.gainExperience(PLAYER, MINER, new XPAmount(40));

        // then
        ArgumentCaptor<PlayerJobProgression> saved = ArgumentCaptor.forClass(PlayerJobProgression.class);
        verify(jobPlayerProgressionRepository).save(saved.capture());
        assertEquals(0, levelsGained);
        assertEquals(new XPAmount(40), saved.getValue().getExperience());
    }

    @Test
    void gainExperience_returnsLevelsGainedAndSavesNewLevel() {
        // when
        int levelsGained = service.gainExperience(PLAYER, MINER, new XPAmount(150));

        // then
        ArgumentCaptor<PlayerJobProgression> saved = ArgumentCaptor.forClass(PlayerJobProgression.class);
        verify(jobPlayerProgressionRepository).save(saved.capture());
        assertEquals(1, levelsGained);
        assertEquals(new JobLevel(2), saved.getValue().getLevel());
        assertEquals(new XPAmount(50), saved.getValue().getExperience());
        assertEquals(new TalentPoints(2), saved.getValue().getAvailableTalentPoints());
    }

    @Test
    void getExperienceProgress_givesLevelExperienceAndRequiredExperience() {
        // when
        JobExperienceProgress progress = service.getExperienceProgress(PLAYER, MINER);

        // then
        assertEquals(JobLevel.START, progress.level());
        assertEquals(XPAmount.ZERO, progress.experience());
        assertEquals(new XPAmount(100), progress.requiredExperience());
    }
}
