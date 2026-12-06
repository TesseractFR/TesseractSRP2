package onl.tesseract.srp.market.adapter.serverside.territory;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.TerritoryType;
import onl.tesseract.srp.market.domain.port.serverside.shop.TerritoryPort;
import onl.tesseract.srp.territory.domain.model.campement.Campement;
import onl.tesseract.srp.territory.domain.model.guild.Guild;
import onl.tesseract.srp.territory.domain.port.userside.campement.CampementService;
import onl.tesseract.srp.territory.domain.port.userside.guild.GuildService;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Retrouve le type de territoire, le campement et la guilde d'un chunk au moyen des services du module territory. */
@Component
public class TerritoryServiceTerritoryPort implements TerritoryPort {

    private final CampementService campementService;
    private final GuildService guildService;

    public TerritoryServiceTerritoryPort(CampementService campementService, GuildService guildService) {
        this.campementService = campementService;
        this.guildService = guildService;
    }

    @Override
    public Optional<TerritoryType> findTerritoryType(ChunkCoord chunk) {
        return findCampementOwner(chunk).map(_ -> TerritoryType.CAMPEMENT)
                .or(() -> findGuild(chunk).map(_ -> TerritoryType.GUILD));
    }

    @Override
    public Optional<PlayerId> findCampementOwner(ChunkCoord chunk) {
        return Optional.ofNullable(campementService.getByChunk(chunk))
                .map(Campement::getOwnerID)
                .map(PlayerId::new);
    }

    @Override
    public Optional<GuildId> findGuild(ChunkCoord chunk) {
        return Optional.ofNullable(guildService.getByChunk(chunk))
                .map(Guild::getId)
                .map(GuildId::new);
    }
}
