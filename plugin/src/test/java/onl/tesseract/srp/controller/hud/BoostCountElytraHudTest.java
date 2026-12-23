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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BoostCountElytraHudTest {

    private final World world = mock(World.class);
    private final Player player = mock(Player.class);
    private final BoostCountElytraHud hud = new BoostCountElytraHud();

    @Test
    void display_showsFlightDataAndBoostCountWhileGliding() {
        givenPlayerFlying();

        hud.display(player, new ElytraHudState(true, 23, 50, 0.5, true));

        assertEquals("Vitesse: 32 | Alt: 142 | Distance: 864 | Boosts : 23/50", plainText(shownActionBar()));
    }

    @Test
    void display_colorsEachValueWhileGliding() {
        givenPlayerFlying();

        hud.display(player, new ElytraHudState(true, 23, 50, 0.5, true));

        Map<String, TextColor> colors = colorsByText(shownActionBar());
        assertEquals(NamedTextColor.AQUA, colors.get("32"));
        assertEquals(NamedTextColor.GREEN, colors.get("142"));
        assertEquals(NamedTextColor.YELLOW, colors.get("864"));
        assertEquals(NamedTextColor.LIGHT_PURPLE, colors.get("23/50"));
    }

    @Test
    void display_showsOnlyBoostCountOnTheGround() {
        hud.display(player, new ElytraHudState(false, 23, 50, 0.5, true));

        assertEquals("Boosts : 23/50", plainText(shownActionBar()));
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
