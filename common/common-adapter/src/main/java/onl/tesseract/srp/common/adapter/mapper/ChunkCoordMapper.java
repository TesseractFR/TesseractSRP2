package onl.tesseract.srp.common.adapter.mapper;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import org.bukkit.Chunk;
import org.bukkit.Location;

/**
 * Convertit les chunks et positions Bukkit en {@link ChunkCoord} du domaine.
 */
public final class ChunkCoordMapper {
    private ChunkCoordMapper() {
    }

    /**
     * Renvoie le chunk qui contient la position Bukkit.
     */
    public static ChunkCoord toChunkCoord(Location location) {
        return new ChunkCoord(location.getBlockX() >> 4, location.getBlockZ() >> 4, location.getWorld().getName());
    }

    /**
     * Convertit un chunk Bukkit en {@link ChunkCoord}.
     */
    public static ChunkCoord toChunkCoord(Chunk chunk) {
        return new ChunkCoord(chunk.getX(), chunk.getZ(), chunk.getWorld().getName());
    }
}

