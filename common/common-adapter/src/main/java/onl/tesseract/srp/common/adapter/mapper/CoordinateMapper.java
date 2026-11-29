package onl.tesseract.srp.common.adapter.mapper;

import onl.tesseract.srp.common.domain.model.Coordinate;
import org.bukkit.Location;

/**
 * Convertit les positions Bukkit en {@link Coordinate} du domaine.
 */
public final class CoordinateMapper {
    private CoordinateMapper() {
    }

    /**
     * Convertit une position Bukkit en {@link Coordinate}, chunk compris.
     */
    public static Coordinate toCoordinate(Location location) {
        return new Coordinate(location.getX(), location.getY(), location.getZ(),
                ChunkCoordMapper.toChunkCoord(location));
    }
}
