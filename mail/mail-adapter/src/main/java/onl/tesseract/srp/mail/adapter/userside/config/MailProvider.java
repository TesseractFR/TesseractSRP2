package onl.tesseract.srp.mail.adapter.userside.config;

import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;
import onl.tesseract.srp.mail.domain.port.userside.MailDeletionService;
import onl.tesseract.srp.mail.domain.port.userside.MailReadingService;
import onl.tesseract.srp.mail.domain.port.userside.MailSendingService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Déclare les services du courrier, qui n'ont aucune annotation Spring. */
@Configuration
public class MailProvider {

    @Bean
    public MailSendingService mailSendingService(MailRepository mailRepository) {
        return new MailSendingService(mailRepository, Clock.systemUTC());
    }

    @Bean
    public MailReadingService mailReadingService(MailRepository mailRepository) {
        return new MailReadingService(mailRepository);
    }

    @Bean
    public MailDeletionService mailDeletionService(MailRepository mailRepository) {
        return new MailDeletionService(mailRepository);
    }
}
