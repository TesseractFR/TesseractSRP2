package onl.tesseract.srp.market.adapter.serverside.territory;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildShopPermissionPort;
import onl.tesseract.srp.territory.domain.model.guild.enums.GuildRole;
import onl.tesseract.srp.territory.domain.port.userside.guild.GuildService;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Dit qui gère les shops d'une guilde au moyen de {@link GuildService} : le chef et les adjoints, en attendant
 * la refonte des permissions de guilde.
 */
@Component
public class GuildServiceShopPermissionPort implements GuildShopPermissionPort {

    private final GuildService guildService;

    public GuildServiceShopPermissionPort(GuildService guildService) {
        this.guildService = guildService;
    }

    @Override
    public boolean canManageShops(GuildId guildId, PlayerId player) {
        return Optional.ofNullable(guildService.getGuildByMember(player.value()))
                .filter(guild -> guild.getId().equals(guildId.value()))
                .map(guild -> guild.getMemberRole(player.value()))
                .filter(role -> role.compareTo(GuildRole.Adjoint) >= 0)
                .isPresent();
    }
}
