package onl.tesseract.srp.player.adapter.userside.config;

import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.player.domain.port.serverside.PlayerMoneyRepository;
import onl.tesseract.srp.player.domain.port.serverside.PlayerRepository;
import onl.tesseract.srp.player.domain.port.userside.PlayerIlluminationService;
import onl.tesseract.srp.player.domain.port.userside.PlayerMoneyService;
import onl.tesseract.srp.player.domain.port.userside.PlayerRankService;
import onl.tesseract.srp.player.domain.port.userside.SrpPlayerProfileService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Assemble les services du domaine joueur, un par cas d'usage. */
@Configuration
public class PlayerProvider {

    @Bean
    public SrpPlayerProfileService srpPlayerProfileService(PlayerRepository playerRepository,
                                                           PlayerMoneyRepository playerMoneyRepository) {
        return new SrpPlayerProfileService(playerRepository, playerMoneyRepository);
    }

    @Bean
    public PlayerRankService playerRankService(SrpPlayerProfileService srpPlayerProfileService,
                                               PlayerMoneyRepository playerMoneyRepository,
                                               EventPublisher eventPublisher) {
        return new PlayerRankService(srpPlayerProfileService, playerMoneyRepository, eventPublisher);
    }

    @Bean
    public PlayerMoneyService playerMoneyService(SrpPlayerProfileService srpPlayerProfileService,
                                                 PlayerMoneyRepository playerMoneyRepository) {
        return new PlayerMoneyService(srpPlayerProfileService, playerMoneyRepository);
    }

    @Bean
    public PlayerIlluminationService playerIlluminationService(SrpPlayerProfileService srpPlayerProfileService) {
        return new PlayerIlluminationService(srpPlayerProfileService);
    }
}
