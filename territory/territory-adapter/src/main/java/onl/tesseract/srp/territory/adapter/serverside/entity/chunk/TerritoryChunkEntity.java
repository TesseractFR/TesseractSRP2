package onl.tesseract.srp.territory.adapter.serverside.entity.chunk;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type")
@Table(name = "t_territory_chunks")
@Getter
@Setter
@NoArgsConstructor
public abstract class TerritoryChunkEntity {

    @EmbeddedId
    protected ChunkEntityId chunkEntityId;
}

