package onl.tesseract.srp.player.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.Repository;
import onl.tesseract.srp.player.domain.model.SrpPlayer;

/**
 * Persistance du profil SRP des joueurs. {@link #findById} renvoie vide pour un joueur qui n'a encore
 * rien enregistré.
 */
public interface PlayerRepository extends Repository<SrpPlayer, PlayerId> {
}
