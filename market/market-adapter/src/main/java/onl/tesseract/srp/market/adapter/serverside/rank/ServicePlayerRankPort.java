package onl.tesseract.srp.market.adapter.serverside.rank;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.PlayerGrade;
import onl.tesseract.srp.market.domain.port.serverside.PlayerRankPort;
import onl.tesseract.srp.player.domain.port.userside.SrpPlayerProfileService;
import org.springframework.stereotype.Component;

/** Donne le grade d'un joueur au moyen de {@link SrpPlayerProfileService}, désigné par le nom de son {@code PlayerRank}. */
@Component
public class ServicePlayerRankPort implements PlayerRankPort {

    private final SrpPlayerProfileService srpPlayerProfileService;

    public ServicePlayerRankPort(SrpPlayerProfileService srpPlayerProfileService) {
        this.srpPlayerProfileService = srpPlayerProfileService;
    }

    @Override
    public PlayerGrade getPlayerGrade(PlayerId player) {
        return new PlayerGrade(srpPlayerProfileService.getPlayer(player).getRank().name());
    }
}
