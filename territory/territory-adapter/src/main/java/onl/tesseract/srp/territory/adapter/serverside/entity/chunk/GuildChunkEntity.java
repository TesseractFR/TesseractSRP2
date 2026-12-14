package onl.tesseract.srp.territory.adapter.serverside.entity.chunk;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;

import java.util.UUID;

/**
 * Chunk appartenant à une guilde. Seul l'identifiant de la guilde est stocké, pour que lire
 * ou claim un chunk ne charge pas toute la guilde.
 */
@Entity
@DiscriminatorValue("GUILD")
@Getter
public class GuildChunkEntity extends TerritoryChunkEntity {

    @Column(name = "guild_id")
    private UUID guildId;

    public GuildChunkEntity() {}

    public GuildChunkEntity(ChunkEntityId chunkEntityId, UUID guildId) {
        this.chunkEntityId = chunkEntityId;
        this.guildId = guildId;
    }
}
