package onl.tesseract.srp.common.adapter.mapper;

import onl.tesseract.srp.common.domain.model.Coordinate;
import org.bukkit.Bukkit;
import org.bukkit.Location;

/**
 * Convertit les {@link Coordinate} du domaine en positions Bukkit.
 */
public final class LocationMapper {
    private LocationMapper() {
    }

    /**
     * Convertit une {@link Coordinate} en position Bukkit. Le monde n'est pas vérifié : s'il n'existe pas, la position n'a pas de monde.
     */
    public static Location toLocation(Coordinate coordinate) {
        var world = Bukkit.getWorld(coordinate.chunkCoord().world());
        return new Location(world, coordinate.x(), coordinate.y(), coordinate.z());
    }
}

