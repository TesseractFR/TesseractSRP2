package onl.tesseract.srp.controller.hud;

import lombok.NonNull;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.event.equipment.invocable.ElytraHud;
import onl.tesseract.lib.event.equipment.invocable.ElytraHudState;
import org.bukkit.entity.Player;

/**
 * Affichage SRP des ailes dans la barre d'action : les boosts sont comptés (« 23/50 ») au lieu d'être dessinés un par un.
 * Les données de vol ne sont montrées qu'en vol.
 */
@org.springframework.stereotype.Component
public class BoostCountElytraHud implements ElytraHud {

    private static final int TICKS_PER_SECOND = 20;
    private static final Component SEPARATOR = Component.text(" | ", NamedTextColor.DARK_GRAY);

    @Override
    public void display(@NonNull Player player, @NonNull ElytraHudState state) {
        TextComponent.Builder line = Component.text();
        if (state.gliding()) {
            line.append(flightData(player)).append(SEPARATOR);
        }
        player.sendActionBar(line.append(boostCount(state)).build());
    }

    private Component flightData(Player player) {
        int speed = (int) (player.getVelocity().length() * TICKS_PER_SECOND);
        int distance = (int) player.getLocation().distance(player.getCompassTarget());
        return Component.text()
                .append(Component.text("Vitesse: "), Component.text(speed, NamedTextColor.AQUA), SEPARATOR)
                .append(Component.text("Alt: "), Component.text(player.getLocation().getBlockY(), NamedTextColor.GREEN), SEPARATOR)
                .append(Component.text("Distance: "), Component.text(distance, NamedTextColor.YELLOW))
                .build();
    }

    private Component boostCount(ElytraHudState state) {
        return Component.text("Boosts : ")
                .append(Component.text(state.charges() + "/" + state.maxCharges(), NamedTextColor.LIGHT_PURPLE));
    }
}
