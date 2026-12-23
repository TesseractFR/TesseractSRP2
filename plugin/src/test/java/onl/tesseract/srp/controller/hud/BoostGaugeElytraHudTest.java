package onl.tesseract.srp.controller.hud;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import onl.tesseract.lib.event.equipment.invocable.ElytraHudState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BoostGaugeElytraHudTest {

    private static final String FLIGHT_DATA = "Vitesse: 32 | Alt: 142 | Distance: 864";

    private final World world = mock(World.class);
    private final Player player = mock(Player.class);
    private final ElytraBoostGauge boostGauge = mock(ElytraBoostGauge.class);
    private final VanillaTextWidthCalculator textWidthCalculator = new VanillaTextWidthCalculator();
    private final BoostGaugeElytraHud hud = new BoostGaugeElytraHud(boostGauge, textWidthCalculator);

    @Test
    void display_showsGaugeThenFlightDataWhileGliding() {
        ElytraHudState state = new ElytraHudState(true, 23, 50, 0.5, true);
        givenPlayerFlying();
        givenGauge(state, textWidthCalculator.calculateWidth(FLIGHT_DATA));

        hud.display(player, state);

        assertEquals("[jauge]" + FLIGHT_DATA, plainText(shownActionBar()));
    }

    @Test
    void display_colorsEachValueWhileGliding() {
        ElytraHudState state = new ElytraHudState(true, 23, 50, 0.5, true);
        givenPlayerFlying();
        givenGauge(state, textWidthCalculator.calculateWidth(FLIGHT_DATA));

        hud.display(player, state);

        Map<String, TextColor> colors = colorsByText(shownActionBar());
        assertEquals(NamedTextColor.AQUA, colors.get("32"));
        assertEquals(NamedTextColor.GREEN, colors.get("142"));
        assertEquals(NamedTextColor.YELLOW, colors.get("864"));
    }

    @Test
    void display_showsOnlyTheGaugeOnTheGround() {
        ElytraHudState state = new ElytraHudState(false, 23, 50, 0.5, true);
        givenGauge(state, 0);

        hud.display(player, state);

        assertEquals("[jauge]", plainText(shownActionBar()));
    }

    @Test
    void display_showsBoostCountAsTextWhileGlidingWithoutImages() {
        givenPlayerFlying();

        hud.display(player, new ElytraHudState(true, 23, 50, 0.5, true));

        Component actionBar = shownActionBar();
        assertEquals(FLIGHT_DATA + " | Boosts : 23/50", plainText(actionBar));
        assertEquals(NamedTextColor.LIGHT_PURPLE, colorsByText(actionBar).get("23/50"));
    }

    @Test
    void display_showsBoostCountAsTextOnTheGroundWithoutImages() {
        hud.display(player, new ElytraHudState(false, 23, 50, 0.5, true));

        assertEquals("Boosts : 23/50", plainText(shownActionBar()));
    }

    @Test
    void display_sendsNothingOnTheGroundWithAllBoosts() {
        hud.display(player, new ElytraHudState(false, 50, 50, 0, true));

        verify(player, never()).sendActionBar(any(Component.class));
    }

    @Test
    void display_clearsTheGaugeOnlyOnceWhenBoostsBecomeFullOnTheGround() {
        hud.display(player, new ElytraHudState(false, 49, 50, 0.9, true));

        hud.display(player, new ElytraHudState(false, 50, 50, 0, true));
        hud.display(player, new ElytraHudState(false, 50, 50, 0, true));

        verify(player, times(1)).sendActionBar(Component.empty());
        verify(player, times(2)).sendActionBar(any(Component.class));
    }

    @Test
    void display_clearsTheGaugeOnlyOnceUnderWater() {
        ElytraHudState state = new ElytraHudState(false, 23, 50, 0.5, true);
        hud.display(player, state);
        when(player.isUnderWater()).thenReturn(true);

        hud.display(player, state);
        hud.display(player, state);

        verify(player, times(1)).sendActionBar(Component.empty());
        verify(player, times(2)).sendActionBar(any(Component.class));
    }

    @Test
    void display_sendsNothingWhileAirBubblesAreRefilling() {
        when(player.getRemainingAir()).thenReturn(299);
        when(player.getMaximumAir()).thenReturn(300);

        hud.display(player, new ElytraHudState(false, 23, 50, 0.5, true));

        verify(player, never()).sendActionBar(any(Component.class));
    }

    @Test
    void display_showsTheGaugeAgainWhenABoostIsUsed() {
        hud.display(player, new ElytraHudState(false, 50, 50, 0, true));

        hud.display(player, new ElytraHudState(false, 49, 50, 0, true));

        assertEquals("Boosts : 49/50", plainText(shownActionBar()));
    }

    @Test
    void display_keepsTheFullGaugeWhileGliding() {
        ElytraHudState state = new ElytraHudState(true, 50, 50, 0, true);
        givenPlayerFlying();
        givenGauge(state, textWidthCalculator.calculateWidth(FLIGHT_DATA));

        hud.display(player, state);

        assertEquals("[jauge]" + FLIGHT_DATA, plainText(shownActionBar()));
    }

    private void givenGauge(ElytraHudState state, int textWidth) {
        when(boostGauge.createGauge(state, textWidth)).thenReturn(Optional.of(Component.text("[jauge]")));
    }

    private void givenPlayerFlying() {
        when(player.getVelocity()).thenReturn(new Vector(1.625, 0, 0));
        when(player.getLocation()).thenReturn(new Location(world, 0, 142, 0));
        when(player.getCompassTarget()).thenReturn(new Location(world, 864, 142, 0));
    }

    private Component shownActionBar() {
        ArgumentCaptor<Component> actionBar = ArgumentCaptor.forClass(Component.class);
        verify(player).sendActionBar(actionBar.capture());
        return actionBar.getValue();
    }

    private String plainText(Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component);
    }

    private Map<String, TextColor> colorsByText(Component component) {
        Map<String, TextColor> colors = new HashMap<>();
        colors.put(plainText(component.children(List.of())), component.color());
        component.children().forEach(child -> colors.putAll(colorsByText(child)));
        return colors;
    }
}
