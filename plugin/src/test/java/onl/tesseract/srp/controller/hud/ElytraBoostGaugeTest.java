package onl.tesseract.srp.controller.hud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.ShadowColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import onl.tesseract.lib.event.equipment.invocable.ElytraHudState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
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

    @Test
    void createGauge_placesTheChargingBoltInItsHoleThenTheCountThenComesBackToTheText() {
        Component gauge = boostGauge.createGauge(boosts(23), 188).orElseThrow();

        assertEquals("<104>[gauge_charging_4]<-40>[charging_bolt]<33><4>[digit_2][digit_3]<-203>", plainText(gauge));
    }

    @Test
    void createGauge_hasNoChargingBoltWithAllBoosts() {
        Component gauge = boostGauge.createGauge(boosts(50), 188).orElseThrow();

        assertEquals("<104>[gauge_10]<4>[digit_5][digit_0]<-203>", plainText(gauge));
    }

    @Test
    void createGauge_colorsOnlyTheChargingBolt() {
        ElytraHudState state = boosts(23);

        Component gauge = boostGauge.createGauge(state, 0).orElseThrow();

        assertEquals(List.of("[charging_bolt]"), coloredTexts(gauge, ElytraBoostGaugeFill.of(state).chargingColor()));
    }

    @Test
    void createGauge_isWhiteWithoutShadow() {
        Component gauge = boostGauge.createGauge(boosts(23), 0).orElseThrow();

        assertEquals(NamedTextColor.WHITE, gauge.color());
        assertEquals(ShadowColor.none(), gauge.shadowColor());
    }

    @Test
    void createGauge_isEmptyWhenTheGaugeImageIsMissing() {
        when(fontImagePort.findImage("tesseract:elytra_boost_gauge_charging_4")).thenReturn(Optional.empty());

        assertTrue(boostGauge.createGauge(boosts(23), 0).isEmpty());
    }

    @Test
    void createGauge_isEmptyWhenTheChargingBoltImageIsMissing() {
        when(fontImagePort.findImage("tesseract:elytra_boost_charging_bolt")).thenReturn(Optional.empty());

        assertTrue(boostGauge.createGauge(boosts(23), 0).isEmpty());
    }

    @Test
    void createGauge_isEmptyWhenADigitImageIsMissing() {
        when(fontImagePort.findImage("tesseract:elytra_boost_digit_3")).thenReturn(Optional.empty());

        assertTrue(boostGauge.createGauge(boosts(23), 0).isEmpty());
    }

    @Test
    void createGauge_comesBackOnceTheImagesAreLoaded() {
        when(fontImagePort.findImage("tesseract:elytra_boost_gauge_charging_4"))
                .thenReturn(Optional.empty(), Optional.of("[gauge_charging_4]"));

        assertTrue(boostGauge.createGauge(boosts(23), 0).isEmpty());
        assertTrue(boostGauge.createGauge(boosts(23), 0).isPresent());
    }

    private String plainText(Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component);
    }

    private List<String> coloredTexts(Component component, TextColor color) {
        List<String> texts = new ArrayList<>();
        if (color.equals(component.color())) {
            texts.add(plainText(component));
        }
        component.children().forEach(child -> texts.addAll(coloredTexts(child, color)));
        return texts;
    }

    private ElytraHudState boosts(int charges) {
        return new ElytraHudState(true, charges, 50, 0.5, true);
    }
}
