package onl.tesseract.srp.teleportation.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.PlayerId;

/** Fournit les réglages de téléportation propres à chaque joueur : délai de son grade et animation choisie. */
public interface TeleportationSettingsPort {

    /**
     * Lit les réglages de téléportation du joueur.
     * Un joueur sans profil enregistré reçoit les valeurs par défaut ; le joueur n'a pas besoin d'être connecté.
     *
     * @param playerId joueur concerné
     * @return les réglages du joueur, jamais vide
     */
    Settings getSettings(PlayerId playerId);

    /**
     * Réglages de téléportation d'un joueur.
     *
     * @param duration    délai avant la téléportation, en ticks
     * @param animationId identifiant de l'animation à jouer
     */
    record Settings(int duration, String animationId) {
    }
}
