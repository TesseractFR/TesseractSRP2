package onl.tesseract.srp.teleportation.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;

/**
 * Effets visuels, sonores et messages qui accompagnent une téléportation différée.
 * Les opérations sur un joueur non connecté sont sans effet et ne lèvent pas d'exception.
 */
public interface TeleportationEffectsPort {

    /**
     * Applique au joueur la cécité et la nausée de la téléportation, pour une durée calée sur le délai.
     * Sans effet si le joueur n'est pas connecté.
     *
     * @param playerId joueur concerné
     * @param duration délai de la téléportation, en ticks
     */
    void applyTeleportEffects(PlayerId playerId, int duration);

    /**
     * Joue le son de portail à la position du joueur.
     * Sans effet si le joueur n'est pas connecté.
     *
     * @param playerId joueur concerné
     */
    void playPortalSound(PlayerId playerId);

    /**
     * Lance une animation de téléportation à une position, visible par les joueurs proches.
     * Ne dépend d'aucun joueur : l'animation est jouée même si personne n'est connecté.
     *
     * @param location    position où jouer l'animation ; son monde doit exister sur le serveur
     * @param animationId identifiant de l'animation
     * @param duration    durée de l'animation, en ticks
     * @throws IllegalArgumentException si aucune animation ne porte cet identifiant
     */
    void animate(Coordinate location, String animationId, double duration);

    /**
     * Retire au joueur la cécité appliquée au début de la téléportation, quand elle est annulée.
     * Sans effet si le joueur n'est pas connecté ou n'a pas de cécité.
     *
     * @param playerId joueur concerné
     */
    void removeBlindness(PlayerId playerId);

    /**
     * Prévient le joueur que sa téléportation est annulée.
     * Sans effet si le joueur n'est pas connecté.
     *
     * @param playerId joueur concerné
     */
    void sendCancelledMessage(PlayerId playerId);
}
