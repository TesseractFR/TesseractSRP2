package onl.tesseract.srp.market.adapter.userside.controller.message;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MarketMessageFormatterTest {

    private static final Instant NOW = Instant.parse("2026-12-23T10:00:00Z");

    private final MarketMessageFormatter marketMessageFormatter = new MarketMessageFormatter();

    @Test
    void formatRemainingTime_showsTheTwoLargestUnits() {
        // when / then
        assertEquals("2 j 5 h", formatRemaining(Duration.ofDays(2).plusHours(5).plusMinutes(30)));
        assertEquals("3 h 12 min", formatRemaining(Duration.ofHours(3).plusMinutes(12)));
        assertEquals("4 min", formatRemaining(Duration.ofMinutes(4).plusSeconds(59)));
    }

    private String formatRemaining(Duration remaining) {
        return marketMessageFormatter.formatRemainingTime(NOW.plus(remaining), NOW);
    }
}
