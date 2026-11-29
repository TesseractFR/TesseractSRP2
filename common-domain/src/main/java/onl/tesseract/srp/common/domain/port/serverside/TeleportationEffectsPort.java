package onl.tesseract.srp.common.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;

/**
 * Effets visuels, sonores et messages qui accompagnent une téléportation différée.
 * Les opérations sur un joueur non connecté sont sans effet.
 */
public interface TeleportationEffectsPort {

    /**
     * Applique au joueur les effets de potion de la téléportation.
     *
     * @param playerId joueur concerné
     * @param duration durée de la téléportation, en ticks
     */
    void applyTeleportEffects(PlayerId playerId, int duration);

    /**
     * Joue le son de portail pour le joueur.
     *
     * @param playerId joueur concerné
     */
    void playPortalSound(PlayerId playerId);

    /**
     * Lance une animation de téléportation à une position.
     *
     * @param location    position où jouer l'animation
     * @param animationId identifiant de l'animation
     * @param duration    durée de l'animation, en ticks
     */
    void animate(Coordinate location, String animationId, double duration);

    /**
     * Retire au joueur la cécité appliquée par la téléportation.
     *
     * @param playerId joueur concerné
     */
    void removeBlindness(PlayerId playerId);

    /**
     * Prévient le joueur que sa téléportation est annulée.
     *
     * @param playerId joueur concerné
     */
    void sendCancelledMessage(PlayerId playerId);
}
