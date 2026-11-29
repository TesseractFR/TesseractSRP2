package onl.tesseract.srp.common.domain.model;

/**
 * Coordonnées d'un chunk dans un monde.
 *
 * @param x     coordonnée x du chunk
 * @param z     coordonnée z du chunk
 * @param world nom du monde, non null et non vide
 */
public record ChunkCoord(int x, int z, String world){

    public ChunkCoord {
        if (world == null || world.isBlank()) {
            throw new IllegalArgumentException("Le monde d'un chunk ne peut pas être vide.");
        }
    }

    @Override
    public String toString(){
        return x+", "+z+", "+world;
    }
}
