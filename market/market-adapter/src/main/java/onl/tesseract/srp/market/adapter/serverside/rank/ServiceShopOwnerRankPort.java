package onl.tesseract.srp.market.adapter.serverside.rank;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.ShopOwnerRank;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopOwnerRankPort;
import onl.tesseract.srp.player.domain.port.userside.SrpPlayerProfileService;
import onl.tesseract.srp.territory.domain.port.userside.guild.GuildService;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Donne le grade d'un joueur et le rang d'une guilde au moyen de {@link SrpPlayerProfileService} et de
 * {@link GuildService}, désignés par le nom de leur {@code PlayerRank} ou de leur {@code GuildRank}.
 */
@Component
public class ServiceShopOwnerRankPort implements ShopOwnerRankPort {

    private final SrpPlayerProfileService srpPlayerProfileService;
    private final GuildService guildService;

    public ServiceShopOwnerRankPort(SrpPlayerProfileService srpPlayerProfileService, GuildService guildService) {
        this.srpPlayerProfileService = srpPlayerProfileService;
        this.guildService = guildService;
    }

    @Override
    public ShopOwnerRank getPlayerGrade(PlayerId player) {
        return new ShopOwnerRank(srpPlayerProfileService.getPlayer(player).getRank().name());
    }

    @Override
    public ShopOwnerRank getGuildRank(GuildId guildId) {
        return Optional.ofNullable(guildService.getById(guildId.value()))
                .map(guild -> new ShopOwnerRank(guild.getRank().name()))
                .orElseThrow(() -> new IllegalStateException("La guilde " + guildId.value() + " n'existe pas"));
    }
}
