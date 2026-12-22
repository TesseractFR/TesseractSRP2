package onl.tesseract.srp.mail.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** Accès aux campements, pour savoir où un joueur peut avoir sa boîte aux lettres. */
public interface CampementPort {
    /** @return {@code true} si le chunk fait partie du campement dont ce joueur est propriétaire */
    boolean isInOwnCampement(PlayerId player, ChunkCoord chunkCoord);
}
