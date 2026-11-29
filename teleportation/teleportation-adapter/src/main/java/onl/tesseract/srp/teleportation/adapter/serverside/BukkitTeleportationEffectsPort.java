package onl.tesseract.srp.teleportation.adapter.serverside;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.core.cosmetics.TeleportationAnimation;
import onl.tesseract.srp.common.adapter.mapper.LocationMapper;
import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.teleportation.domain.port.serverside.TeleportationEffectsPort;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Optional;

/** Effets de téléportation joués avec l'API Bukkit et les animations Tesseract. */
@org.springframework.stereotype.Component
public class BukkitTeleportationEffectsPort implements TeleportationEffectsPort {

    private final Plugin plugin;

    public BukkitTeleportationEffectsPort(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void applyTeleportEffects(PlayerId playerId, int duration) {
        findPlayer(playerId).ifPresent(player -> {
            player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, duration + 20, 1));
            player.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, (int) (duration * 1.75f), 1));
        });
    }

    @Override
    public void playPortalSound(PlayerId playerId) {
        findPlayer(playerId).ifPresent(player -> player.playSound(player.getLocation(), Sound.BLOCK_PORTAL_TRIGGER, 1f, 1f));
    }

    @Override
    public void animate(Coordinate location, String animationId, double duration) {
        TeleportationAnimation.valueOf(animationId).animate(
                plugin, LocationMapper.toLocation(location), duration);
    }

    @Override
    public void removeBlindness(PlayerId playerId) {
        findPlayer(playerId).ifPresent(player -> player.removePotionEffect(PotionEffectType.BLINDNESS));
    }

    @Override
    public void sendCancelledMessage(PlayerId playerId) {
        findPlayer(playerId).ifPresent(player -> player.sendMessage(Component.text("Téléportation annulée.", NamedTextColor.RED)));
    }

    private Optional<Player> findPlayer(PlayerId playerId) {
        return Optional.ofNullable(Bukkit.getPlayer(playerId.value()));
    }
}
