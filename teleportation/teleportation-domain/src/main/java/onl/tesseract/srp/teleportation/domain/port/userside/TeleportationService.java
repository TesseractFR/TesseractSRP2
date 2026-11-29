package onl.tesseract.srp.teleportation.domain.port.userside;

import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.PlayerLocationPort;
import onl.tesseract.srp.common.domain.port.serverside.TaskSchedulerPort;
import onl.tesseract.srp.teleportation.domain.port.serverside.TeleportationEffectsPort;
import onl.tesseract.srp.teleportation.domain.port.serverside.TeleportationPort;
import onl.tesseract.srp.teleportation.domain.port.serverside.TeleportationSettingsPort;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/** Orchestre la téléportation différée sans dépendre de Bukkit ni d'une autre plateforme. */
public class TeleportationService {
    private final TeleportationPort teleportationPort;
    private final PlayerLocationPort playerLocationPort;
    private final TeleportationEffectsPort effectsPort;
    private final TaskSchedulerPort taskSchedulerPort;
    private final TeleportationSettingsPort settingsPort;

    public TeleportationService(TeleportationPort teleportationPort,
                                PlayerLocationPort playerLocationPort,
                                TeleportationEffectsPort effectsPort,
                                TaskSchedulerPort taskSchedulerPort,
                                TeleportationSettingsPort settingsPort) {
        this.teleportationPort = Objects.requireNonNull(teleportationPort);
        this.playerLocationPort = Objects.requireNonNull(playerLocationPort);
        this.effectsPort = Objects.requireNonNull(effectsPort);
        this.taskSchedulerPort = Objects.requireNonNull(taskSchedulerPort);
        this.settingsPort = Objects.requireNonNull(settingsPort);
    }


    /**
     * Téléporte le joueur avec la durée et l'animation de son profil, sans action à la fin.
     * Voir {@link #teleport(PlayerId, Coordinate, int, String, Runnable)} pour le déroulement.
     *
     * @param playerId    joueur à téléporter
     * @param destination position d'arrivée
     * @throws NullPointerException si un argument est null
     */
    public void teleport(PlayerId playerId, Coordinate destination) {
        teleport(playerId, destination, () -> {});
    }

    /**
     * Téléporte le joueur avec la durée et l'animation données, sans action à la fin.
     *
     * @param playerId    joueur à téléporter
     * @param destination position d'arrivée
     * @param duration    délai avant la téléportation, en ticks, positif ou nul
     * @param animationId identifiant de l'animation à jouer
     * @throws NullPointerException     si un argument objet est null
     * @throws IllegalArgumentException si la durée est négative
     */
    public void teleport(PlayerId playerId, Coordinate destination, int duration, String animationId) {
        teleport(playerId, destination, duration, animationId, () -> {});
    }

    /**
     * Téléporte le joueur avec la durée et l'animation de son profil, puis exécute le callback.
     * Voir {@link #teleport(PlayerId, Coordinate, int, String, Runnable)} pour le déroulement.
     *
     * @param playerId    joueur à téléporter
     * @param destination position d'arrivée
     * @param callback    action exécutée juste après la téléportation, jamais si elle est annulée
     * @throws NullPointerException si un argument est null
     */
    public void teleport(PlayerId playerId, Coordinate destination, Runnable callback) {
        var settings = settingsPort.getSettings(playerId);
        teleport(playerId, destination, settings.duration(), settings.animationId(), callback);
    }

    /**
     * Lance une téléportation différée : effets et animation tout de suite, déplacement à la fin du délai.
     * Si le joueur n'est pas connecté, rien n'est lancé et le callback n'est pas exécuté.
     * La téléportation est annulée, sans exécuter le callback, si le joueur change de bloc avant la fin
     * du délai ; elle s'arrête sans message s'il se déconnecte.
     *
     * @param playerId    joueur à téléporter
     * @param destination position d'arrivée
     * @param duration    délai avant la téléportation, en ticks, positif ou nul
     * @param animationId identifiant de l'animation à jouer
     * @param callback    action exécutée juste après la téléportation
     * @throws NullPointerException     si un argument objet est null
     * @throws IllegalArgumentException si la durée est négative
     */
    public void teleport(PlayerId playerId, Coordinate destination, int duration,
                         String animationId, Runnable callback) {
        Objects.requireNonNull(playerId);
        Objects.requireNonNull(destination);
        Objects.requireNonNull(callback);
        if (duration < 0) throw new IllegalArgumentException("La durée de téléportation ne peut pas être négative : " + duration);

        Optional<Coordinate> foundStart = playerLocationPort.findLocation(playerId);
        if (foundStart.isEmpty()) {
            return;
        }
        Coordinate start = foundStart.orElseThrow();
        effectsPort.applyTeleportEffects(playerId, duration);
        effectsPort.playPortalSound(playerId);
        effectsPort.animate(start, animationId, duration);
        if (teleportationPort.isDestinationChunkLoaded(destination)) {
            effectsPort.animate(destination, animationId, duration);
        }

        AtomicInteger elapsedTicks = new AtomicInteger();
        TaskSchedulerPort.Cancellable[] task = new TaskSchedulerPort.Cancellable[1];
        task[0] = taskSchedulerPort.runTimer(0L, 10L, () -> {
            if (elapsedTicks.addAndGet(10) >= duration) {
                task[0].cancel();
                teleportationPort.teleport(playerId, destination);
                callback.run();
                return;
            }
            if (!playerLocationPort.isOnline(playerId)) {
                task[0].cancel();
                return;
            }
            boolean stayedOnStartBlock = playerLocationPort.findLocation(playerId)
                    .map(current -> sameBlock(start, current))
                    .orElse(false);
            if (!stayedOnStartBlock) {
                task[0].cancel();
                effectsPort.removeBlindness(playerId);
                effectsPort.sendCancelledMessage(playerId);
            }
        });
    }

    private boolean sameBlock(Coordinate first, Coordinate second) {
        return Objects.equals(first.chunkCoord().world(), second.chunkCoord().world())
                && (int) Math.floor(first.x()) == (int) Math.floor(second.x())
                && (int) Math.floor(first.y()) == (int) Math.floor(second.y())
                && (int) Math.floor(first.z()) == (int) Math.floor(second.z());
    }
}
