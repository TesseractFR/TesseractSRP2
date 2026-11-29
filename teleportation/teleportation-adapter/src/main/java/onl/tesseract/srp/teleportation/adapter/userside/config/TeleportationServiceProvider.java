package onl.tesseract.srp.teleportation.adapter.userside.config;

import onl.tesseract.srp.common.domain.port.serverside.PlayerLocationPort;
import onl.tesseract.srp.common.domain.port.serverside.TaskSchedulerPort;
import onl.tesseract.srp.teleportation.domain.port.serverside.TeleportationEffectsPort;
import onl.tesseract.srp.teleportation.domain.port.serverside.TeleportationPort;
import onl.tesseract.srp.teleportation.domain.port.serverside.TeleportationSettingsPort;
import onl.tesseract.srp.teleportation.domain.port.userside.TeleportationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TeleportationServiceProvider {

    @Bean
    public TeleportationService teleportationService(TeleportationPort teleportationPort,
                                                     PlayerLocationPort playerLocationPort,
                                                     TeleportationEffectsPort teleportationEffectsPort,
                                                     TaskSchedulerPort taskSchedulerPort,
                                                     TeleportationSettingsPort teleportationSettingsPort) {
        return new TeleportationService(teleportationPort, playerLocationPort, teleportationEffectsPort,
                taskSchedulerPort, teleportationSettingsPort);
    }
}
