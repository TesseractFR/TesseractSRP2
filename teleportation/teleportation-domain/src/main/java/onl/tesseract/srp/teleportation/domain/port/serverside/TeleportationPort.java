package onl.tesseract.srp.teleportation.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** Déplace les joueurs et renseigne sur l'état de leur destination. */
public interface TeleportationPort {

    /**
     * Déplace immédiatement le joueur, sans délai ni effet.
     * Sans effet si le joueur n'est pas connecté.
     * Le monde de la destination doit exister sur le serveur.
     *
     * @param playerId    joueur à déplacer
     * @param destination position d'arrivée
     */
    void teleport(PlayerId playerId, Coordinate destination);

    /**
     * Indique si le chunk de la destination est déjà chargé, sans le charger.
     * Sert à n'animer la destination que si des joueurs peuvent la voir.
     * Le monde de la destination doit exister sur le serveur.
     *
     * @param destination position d'arrivée
     * @return {@code true} si le chunk est chargé
     */
    boolean isDestinationChunkLoaded(Coordinate destination);
}
