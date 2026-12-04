package onl.tesseract.srp.market.domain.port.serverside.shop;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.TerritoryType;

import java.util.Optional;

/** Port d'accès aux territoires, pour savoir où un shop est posé. */
public interface TerritoryPort {
    /** @return le type de territoire de ce chunk, ou {@link Optional#empty()} dans la nature */
    Optional<TerritoryType> findTerritoryType(ChunkCoord chunk);

    /** @return le propriétaire du campement de ce chunk, ou {@link Optional#empty()} s'il n'appartient à aucun campement */
    Optional<PlayerId> findCampementOwner(ChunkCoord chunk);

    /** @return la guilde dont le territoire contient ce chunk, ou {@link Optional#empty()} s'il n'appartient à aucune guilde */
    Optional<GuildId> findGuild(ChunkCoord chunk);
}
