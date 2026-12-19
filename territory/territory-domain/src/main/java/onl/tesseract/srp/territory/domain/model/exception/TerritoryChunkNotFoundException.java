package onl.tesseract.srp.territory.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.ChunkCoord;

/**
 * Ce chunk n'est revendiqué par aucun territoire.
 */
@Getter
public class TerritoryChunkNotFoundException extends RuntimeException {

    private final ChunkCoord chunkCoord;

    public TerritoryChunkNotFoundException(ChunkCoord chunkCoord) {
        super("Chunk not found: " + chunkCoord);
        this.chunkCoord = chunkCoord;
    }
}
