package onl.tesseract.srp.territory.domain.port.serverside;

import onl.tesseract.srp.common.domain.port.serverside.Repository;
import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.territory.domain.model.TerritoryChunk;

import java.util.Collection;

public interface TerritoryChunkRepository extends Repository<TerritoryChunk, ChunkCoord> {

    Collection<TerritoryChunk> findAllByRange(String world, int minX, int maxX, int minZ, int maxZ);
}