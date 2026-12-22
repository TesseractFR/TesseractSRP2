package onl.tesseract.srp.job.domain.port.userside;

import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.source.Source;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/** Limite le butin de la traite, car un même animal peut être trait en boucle. */
public class JobMilkingService {

    private static final Duration COOLDOWN = Duration.ofSeconds(10);

    private final JobHarvestService jobHarvestService;
    private final Clock clock;
    private final Map<PlayerId, Instant> lastMilkings = new HashMap<>();

    public JobMilkingService(JobHarvestService jobHarvestService, Clock clock) {
        this.jobHarvestService = jobHarvestService;
        this.clock = clock;
    }

    public void process(PlayerId playerId, Source source, Coordinate coordinate) {
        Instant now = clock.instant();
        if (now.isBefore(lastMilkings.getOrDefault(playerId, Instant.EPOCH).plus(COOLDOWN))) {
            return;
        }
        lastMilkings.put(playerId, now);
        jobHarvestService.process(playerId, source, coordinate);
    }
}
