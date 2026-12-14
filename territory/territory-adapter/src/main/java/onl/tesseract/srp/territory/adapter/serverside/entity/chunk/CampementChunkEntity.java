package onl.tesseract.srp.territory.adapter.serverside.entity.chunk;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;

import java.util.UUID;

/**
 * Chunk appartenant à un campement. Seul l'identifiant du campement est stocké, pour que lire
 * ou claim un chunk ne charge pas tout le campement.
 */
@Entity
@DiscriminatorValue("CAMPEMENT")
@Getter
public class CampementChunkEntity extends TerritoryChunkEntity {

    @Column(name = "campement_id")
    private UUID campementId;

    public CampementChunkEntity() {}

    public CampementChunkEntity(ChunkEntityId chunkEntityId, UUID campementId) {
        this.chunkEntityId = chunkEntityId;
        this.campementId = campementId;
    }
}
