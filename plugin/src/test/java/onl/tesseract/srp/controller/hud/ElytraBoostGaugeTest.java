package onl.tesseract.srp.controller.hud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.ShadowColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import onl.tesseract.lib.event.equipment.invocable.ElytraHudState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ElytraBoostGaugeTest {

    private final FontImagePort fontImagePort = mock(FontImagePort.class);
    private final ElytraBoostGauge boostGauge = new ElytraBoostGauge(fontImagePort);

    @BeforeEach
    void setUp() {
        when(fontImagePort.findImage(anyString())).thenAnswer(call ->
                Optional.of("[" + call.<String>getArgument(0).replace("tesseract:elytra_boost_", "") + "]"));
        when(fontImagePort.createShift(anyInt())).thenAnswer(call -> "<" + call.getArgument(0) + ">");
    }

    @ParameterizedTest
    @CsvSource({"0,50,0", "1,50,1", "23,50,10", "49,50,19", "50,50,20", "-1,50,0", "55,50,20"})
    void calculateLevel_isEmptyOnlyWithoutBoostAndFullOnlyWithAllBoosts(int charges, int maxCharges, int expectedLevel) {
        assertEquals(expectedLevel, boostGauge.calculateLevel(charges, maxCharges));
    }

    @Test
    void createGauge_placesTheGaugeThenTheCountThenComesBackToTheText() {
        Component gauge = boostGauge.createGauge(boosts(23), 188).orElseThrow();

        assertEquals("<104>[gauge_10]<4>[digit_2][digit_3]<-203>", PlainTextComponentSerializer.plainText().serialize(gauge));
    }

    @Test
    void createGauge_isWhiteWithoutShadow() {
        Component gauge = boostGauge.createGauge(boosts(23), 0).orElseThrow();

        assertEquals(NamedTextColor.WHITE, gauge.color());
        assertEquals(ShadowColor.none(), gauge.shadowColor());
    }

    @Test
    void createGauge_isEmptyWhenTheGaugeImageIsMissing() {
        when(fontImagePort.findImage("tesseract:elytra_boost_gauge_10")).thenReturn(Optional.empty());

        assertTrue(boostGauge.createGauge(boosts(23), 0).isEmpty());
    }

    @Test
    void createGauge_isEmptyWhenADigitImageIsMissing() {
        when(fontImagePort.findImage("tesseract:elytra_boost_digit_3")).thenReturn(Optional.empty());

        assertTrue(boostGauge.createGauge(boosts(23), 0).isEmpty());
    }

    @Test
    void createGauge_comesBackOnceTheImagesAreLoaded() {
        when(fontImagePort.findImage("tesseract:elytra_boost_gauge_10"))
                .thenReturn(Optional.empty(), Optional.of("[gauge_10]"));

        assertTrue(boostGauge.createGauge(boosts(23), 0).isEmpty());
        assertTrue(boostGauge.createGauge(boosts(23), 0).isPresent());
    }

    private ElytraHudState boosts(int charges) {
        return new ElytraHudState(true, charges, 50, 0.5, true);
    }
}
