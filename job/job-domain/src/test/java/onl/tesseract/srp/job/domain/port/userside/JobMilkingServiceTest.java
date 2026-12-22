package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceName;
import onl.tesseract.srp.job.domain.model.source.SourceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JobMilkingServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.randomUUID());
    private static final PlayerId OTHER_PLAYER = new PlayerId(UUID.randomUUID());
    private static final Instant NOW = Instant.parse("2026-12-18T12:00:00Z");
    private static final Source MILK = new Source(new SourceName("MILK_BUCKET"), SourceType.MILK);
    private static final Coordinate COORDINATE = new Coordinate(1.5, 64, 2.5, new ChunkCoord(0, 0, "anterra"));

    private JobHarvestService jobHarvestService;
    private Clock clock;
    private JobMilkingService service;

    @BeforeEach
    void setUp() {
        jobHarvestService = mock(JobHarvestService.class);
        clock = mock(Clock.class);
        when(clock.instant()).thenReturn(NOW);
        service = new JobMilkingService(jobHarvestService, clock);
        service.process(PLAYER, MILK, COORDINATE);
    }

    @Test
    void process_ignoresMilkingDuringCooldown() {
        // given
        when(clock.instant()).thenReturn(NOW.plusSeconds(9));

        // when
        service.process(PLAYER, MILK, COORDINATE);

        // then
        verify(jobHarvestService, times(1)).process(PLAYER, MILK, COORDINATE);
    }

    @Test
    void process_countsAgainAfterCooldown() {
        // given
        when(clock.instant()).thenReturn(NOW.plusSeconds(10));

        // when
        service.process(PLAYER, MILK, COORDINATE);

        // then
        verify(jobHarvestService, times(2)).process(PLAYER, MILK, COORDINATE);
    }

    @Test
    void process_hasOneCooldownPerPlayer() {
        // when
        service.process(OTHER_PLAYER, MILK, COORDINATE);

        // then
        verify(jobHarvestService).process(OTHER_PLAYER, MILK, COORDINATE);
    }
}
