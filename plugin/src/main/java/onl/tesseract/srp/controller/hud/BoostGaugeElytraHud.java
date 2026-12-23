package onl.tesseract.srp.controller.hud;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import onl.tesseract.lib.event.equipment.invocable.ElytraHud;
import onl.tesseract.lib.event.equipment.invocable.ElytraHudState;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Affichage SRP des ailes dans la barre d'action : une jauge de boosts au-dessus de la barre de nourriture,
 * et les données de vol au centre, seulement en vol.
 * <p>
 * Au sol, la jauge disparaît quand elle est pleine, pour laisser la barre d'action aux autres messages,
 * et sous l'eau, où elle recouvrirait les bulles d'air.
 */
@org.springframework.stereotype.Component
@RequiredArgsConstructor
public class BoostGaugeElytraHud implements ElytraHud {

    private static final int TICKS_PER_SECOND = 20;
    private static final Component SEPARATOR = Component.text(" | ", NamedTextColor.DARK_GRAY);

    private final ElytraBoostGauge boostGauge;
    private final VanillaTextWidthCalculator textWidthCalculator;
    /** Joueurs qui voient l'affichage. Les références faibles évitent de suivre les déconnexions. */
    private final Set<Player> viewers = Collections.newSetFromMap(new WeakHashMap<>());

    @Override
    public void display(@NonNull Player player, @NonNull ElytraHudState state) {
        if (isHidden(player, state)) {
            clear(player);
            return;
        }
        viewers.add(player);
        player.sendActionBar(createLine(player, state));
    }

    private boolean isHidden(Player player, ElytraHudState state) {
        return !state.gliding() && (!state.isRecharging() || hasVisibleAirBubbles(player));
    }

    private boolean hasVisibleAirBubbles(Player player) {
        return player.isUnderWater() || player.getRemainingAir() < player.getMaximumAir();
    }

    /** Efface l'affichage une seule fois : un envoi répété masquerait les messages des autres fonctionnalités. */
    private void clear(Player player) {
        if (viewers.remove(player)) {
            player.sendActionBar(Component.empty());
        }
    }

    private Component createLine(Player player, ElytraHudState state) {
        Component flightData = state.gliding() ? flightData(player) : Component.empty();
        int textWidth = textWidthCalculator.calculateWidth(PlainTextComponentSerializer.plainText().serialize(flightData));
        return boostGauge.createGauge(state, textWidth)
                .<Component>map(gauge -> Component.textOfChildren(gauge, flightData))
                .orElseGet(() -> textLine(flightData, state));
    }

    private Component flightData(Player player) {
        Location location = Objects.requireNonNull(player.getLocation(), "position du joueur");
        int speed = (int) (player.getVelocity().length() * TICKS_PER_SECOND);
        int distance = (int) location.distance(player.getCompassTarget());
        return Component.text()
                .append(Component.text("Vitesse: "), Component.text(speed, NamedTextColor.AQUA), SEPARATOR)
                .append(Component.text("Alt: "), Component.text(location.getBlockY(), NamedTextColor.GREEN), SEPARATOR)
                .append(Component.text("Distance: "), Component.text(distance, NamedTextColor.YELLOW))
                .build();
    }

    /** Affichage de secours, quand les images de la jauge ne sont pas chargées. */
    private Component textLine(Component flightData, ElytraHudState state) {
        Component boostCount = Component.text("Boosts : ")
                .append(Component.text(state.charges() + "/" + state.maxCharges(), NamedTextColor.LIGHT_PURPLE));
        return state.gliding() ? Component.textOfChildren(flightData, SEPARATOR, boostCount) : boostCount;
    }
}
