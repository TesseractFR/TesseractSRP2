package onl.tesseract.srp.market.domain.model.shop;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.ChunkCoord;

/** Position du coffre d'un shop : le monde et les coordonnées du bloc. */
public record ShopLocation(@NonNull String world, int x, int y, int z) {

    /** Vérifie que le monde est renseigné. */
    public ShopLocation {
        if (world.isBlank()) {
            throw new IllegalArgumentException("Le monde du coffre d'un shop est renseigné");
        }
    }

    /** @return le chunk du coffre, pour savoir à quel campement ou à quelle guilde il appartient */
    public ChunkCoord toChunkCoord() {
        return new ChunkCoord(x >> 4, z >> 4, world);
    }
}
