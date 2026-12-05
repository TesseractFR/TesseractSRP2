package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.JobExperience;
import onl.tesseract.srp.job.domain.model.JobLevel;
import onl.tesseract.srp.job.domain.model.JobName;
import onl.tesseract.srp.job.domain.model.PlayerJobProgression;
import onl.tesseract.srp.job.domain.model.talent.TalentName;
import onl.tesseract.srp.job.domain.model.talent.TalentPoints;
import onl.tesseract.srp.job.domain.port.serverside.JobPlayerProgressionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JobPlayerProgressionServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("6d677ae7-3bc4-396f-872a-777fca8f354d"));
    private static final JobName JOB_NAME = new JobName("mineur");
    private static final TalentName IRON_UNLOCK = new TalentName("IRON_UNLOCK");
    private static final TalentName IRON_LOOT = new TalentName("IRON_LOOT");

    private JobPlayerProgressionRepository progressionRepository;
    private JobPlayerProgressionService service;

    @BeforeEach
    void setUp() {
        progressionRepository = mock(JobPlayerProgressionRepository.class);
        service = new JobPlayerProgressionService(progressionRepository);
    }

    private PlayerJobProgression storedProgression(Map<TalentName, Integer> talentLevels) {
        PlayerJobProgression progression = new PlayerJobProgression(PLAYER, JOB_NAME, new JobLevel(3),
                new JobExperience(40), new TalentPoints(2), talentLevels);
        when(progressionRepository.getPlayerJobProgression(PLAYER, JOB_NAME)).thenReturn(progression);
        return progression;
    }

    @Test
    void getProgression_returnsStoredProgression() {
        // given
        PlayerJobProgression stored = storedProgression(Map.of());

        // when
        PlayerJobProgression progression = service.getProgression(PLAYER, JOB_NAME);

        // then
        assertSame(stored, progression);
    }

    @Test
    void getTalentLevel_returnsStoredLevelOrZero() {
        // given
        storedProgression(Map.of(IRON_LOOT, 2));

        // when / then
        assertEquals(2, service.getTalentLevel(PLAYER, JOB_NAME, IRON_LOOT));
        assertEquals(0, service.getTalentLevel(PLAYER, JOB_NAME, IRON_UNLOCK));
    }
}
