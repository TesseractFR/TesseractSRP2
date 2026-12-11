package onl.tesseract.srp.commission.adapter.serverside.guild;

import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.port.serverside.GuildMembershipPort;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.territory.domain.model.guild.Guild;
import onl.tesseract.srp.territory.domain.model.guild.enums.GuildRole;
import onl.tesseract.srp.territory.domain.port.userside.guild.GuildService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** Lit l'appartenance et le rôle des joueurs au moyen de {@link GuildService}. */
@Component
public class GuildServiceMembershipPort implements GuildMembershipPort {

    private final GuildService guildService;

    public GuildServiceMembershipPort(GuildService guildService) {
        this.guildService = guildService;
    }

    @Override
    public boolean isMember(GuildId guildId, PlayerId player) {
        return Optional.ofNullable(guildService.getGuildByMember(player.value()))
                .map(Guild::getId)
                .filter(guildId.value()::equals)
                .isPresent();
    }

    /** Les adjoints et le chef gèrent le tableau de leur guilde. */
    @Override
    public boolean canManageBoard(GuildId guildId, PlayerId player) {
        return isMember(guildId, player) && guildService.getMemberRole(player.value()).compareTo(GuildRole.Adjoint) >= 0;
    }

    @Override
    public List<PlayerId> findMembersByGuild(GuildId guildId) {
        // TODO relier à GuildService quand il exposera les membres d'une guilde (module territory).
        return List.of();
    }
}
