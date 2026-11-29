package onl.tesseract.srp.common.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** Déplace les joueurs et renseigne sur l'état de leur destination. */
public interface TeleportationPort {

    /**
     * Téléporte immédiatement le joueur. Sans effet s'il n'est pas connecté.
     *
     * @param playerId    joueur à téléporter
     * @param destination position d'arrivée
     */
    void teleport(PlayerId playerId, Coordinate destination);

    /**
     * Indique si le chunk de la destination est déjà chargé.
     *
     * @param destination position d'arrivée
     * @return {@code true} si le chunk est chargé
     */
    boolean isDestinationChunkLoaded(Coordinate destination);
}
