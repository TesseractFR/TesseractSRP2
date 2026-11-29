package onl.tesseract.srp.common.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;

import java.util.Optional;

/** Lit la présence et la position des joueurs sur le serveur. */
public interface PlayerLocationPort {

    /**
     * Cherche la position actuelle du joueur, au moment de l'appel.
     *
     * @param playerId joueur recherché
     * @return la position du joueur, ou {@link Optional#empty()} s'il n'est pas connecté
     */
    Optional<Coordinate> findLocation(PlayerId playerId);

    /**
     * Indique si le joueur est connecté au serveur, au moment de l'appel.
     *
     * @param playerId joueur recherché
     * @return {@code true} si le joueur est connecté, {@code false} sinon (y compris s'il est inconnu)
     */
    boolean isOnline(PlayerId playerId);
}
