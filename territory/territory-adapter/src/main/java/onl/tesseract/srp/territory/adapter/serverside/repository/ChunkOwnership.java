package onl.tesseract.srp.territory.adapter.serverside.repository;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.ChunkCoord;

import java.util.UUID;

/**
 * Propriétaire d'un chunk revendiqué, tel qu'il est mis en cache. Le cache garde l'identifiant du
 * territoire et non son instance : le territoire est relu dans son propre cache, si bien qu'un chunk
 * en cache ne pointe jamais vers une ancienne instance de guilde ou de campement.
 *
 * @param chunkCoord coordonnée du chunk
 * @param ownerType  type du territoire propriétaire
 * @param ownerId    identifiant du territoire propriétaire
 */
record ChunkOwnership(@NonNull ChunkCoord chunkCoord, @NonNull OwnerType ownerType, @NonNull UUID ownerId) {

    enum OwnerType {
        GUILD,
        CAMPEMENT
    }
}
