package onl.tesseract.srp.common.domain.model;

/**
 * Position précise dans un monde.
 *
 * @param x          coordonnée x
 * @param y          coordonnée y
 * @param z          coordonnée z
 * @param chunkCoord chunk qui contient la position, non null
 */
public record Coordinate(
    double x,
    double y,
    double z,
    ChunkCoord chunkCoord
){

    public Coordinate {
        if (chunkCoord == null) {
            throw new IllegalArgumentException("Le chunk d'une coordonnée ne peut pas être null.");
        }
    }
}
