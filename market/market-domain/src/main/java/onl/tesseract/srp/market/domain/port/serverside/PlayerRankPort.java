package onl.tesseract.srp.market.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.PlayerGrade;

/** Port d'accès au grade des joueurs, qui limite leurs shops de campement et leurs annonces. */
public interface PlayerRankPort {

    /** @return le grade actuel du joueur */
    PlayerGrade getPlayerGrade(PlayerId player);
}
