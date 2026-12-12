package onl.tesseract.srp.market.adapter.serverside.rank;

import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.GuildRank;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildRankPort;
import onl.tesseract.srp.territory.domain.port.userside.guild.GuildService;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Donne le rang d'une guilde au moyen de {@link GuildService}, désigné par le nom de son {@code GuildRank}. */
@Component
public class ServiceGuildRankPort implements GuildRankPort {

    private final GuildService guildService;

    public ServiceGuildRankPort(GuildService guildService) {
        this.guildService = guildService;
    }

    @Override
    public GuildRank getGuildRank(GuildId guildId) {
        return Optional.ofNullable(guildService.getById(guildId.value()))
                .map(guild -> new GuildRank(guild.getRank().name()))
                .orElseThrow(() -> new IllegalStateException("La guilde " + guildId.value() + " n'existe pas"));
    }
}
