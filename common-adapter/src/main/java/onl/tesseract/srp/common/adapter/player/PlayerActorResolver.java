package onl.tesseract.srp.common.adapter.player;

import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;

import java.util.Optional;

/** Retrouve le joueur responsable d'une action, quand l'acteur Bukkit est un joueur ou l'un de ses projectiles. */
public final class PlayerActorResolver {

    private PlayerActorResolver() {
    }

    /**
     * Cherche le joueur derrière un acteur : le joueur lui-même, ou le tireur d'un projectile.
     *
     * @param actor acteur d'un événement Bukkit ; peut être null quand l'API n'en fournit pas
     * @return le joueur responsable, ou {@link Optional#empty()} si l'acteur n'est ni un joueur
     *         ni un projectile tiré par un joueur
     */
    public static Optional<Player> findPlayer(Object actor) {
        if (actor instanceof Player player) {
            return Optional.of(player);
        }
        if (actor instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return Optional.of(shooter);
        }
        return Optional.empty();
    }
}
