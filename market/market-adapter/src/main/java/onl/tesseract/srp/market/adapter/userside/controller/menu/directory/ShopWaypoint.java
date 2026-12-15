package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Repère d'un shop dans la locator bar du joueur : un armor stand invisible posé sur le coffre, qui émet un repère, et
 * que seul ce joueur voit. Il disparaît au bout de cinq minutes : la distance au coffre ne suffit pas, un mur peut le
 * séparer du joueur. Un joueur n'a qu'un repère à la fois.
 */
@Component
public class ShopWaypoint {
    private static final double TRANSMIT_RANGE = 2048;
    public static final Duration LIFETIME = Duration.ofMinutes(5);
    private static final long TICKS_PER_SECOND = 20;

    private final Plugin plugin;
    private final Map<UUID, ArmorStand> markersByPlayer = new HashMap<>();

    public ShopWaypoint(Plugin plugin) {
        this.plugin = plugin;
    }

    /** Pose le repère du coffre pour ce joueur, à la place de son repère précédent. */
    public void show(Player player, ShopLocation location) {
        hide(player.getUniqueId());
        Optional.ofNullable(Bukkit.getWorld(location.world()))
                .ifPresent(world -> show(player, new Location(world, location.x() + 0.5, location.y() + 1, location.z() + 0.5)));
    }

    private void show(Player player, Location target) {
        World world = target.getWorld();
        Chunk chunk = target.getChunk();
        chunk.addPluginChunkTicket(plugin);
        ArmorStand marker = world.spawn(target, ArmorStand.class, stand -> {
            stand.setVisibleByDefault(false);
            stand.setInvisible(true);
            stand.setMarker(true);
            stand.setGravity(false);
            stand.setInvulnerable(true);
            stand.setSilent(true);
            stand.setPersistent(false);
            Optional.ofNullable(stand.getAttribute(Attribute.WAYPOINT_TRANSMIT_RANGE))
                    .ifPresent(range -> range.setBaseValue(TRANSMIT_RANGE));
        });
        player.showEntity(plugin, marker);
        markersByPlayer.put(player.getUniqueId(), marker);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "waypoint modify " + marker.getUniqueId() + " color gold");

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (markersByPlayer.get(player.getUniqueId()) == marker) {
                hide(player.getUniqueId());
            }
        }, LIFETIME.toSeconds() * TICKS_PER_SECOND);
    }

    private void hide(UUID playerId) {
        Optional.ofNullable(markersByPlayer.remove(playerId)).ifPresent(marker -> {
            marker.getChunk().removePluginChunkTicket(plugin);
            marker.remove();
        });
    }
}
