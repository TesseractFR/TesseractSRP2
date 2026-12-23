package onl.tesseract.srp.mail.adapter.userside.config;

import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.mail.adapter.userside.controller.task.MailExpirationTask;
import onl.tesseract.srp.mail.domain.port.serverside.CampementPort;
import onl.tesseract.srp.mail.domain.port.serverside.MailConfigRepository;
import onl.tesseract.srp.mail.domain.port.serverside.MailInventoryPort;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;
import onl.tesseract.srp.mail.domain.port.serverside.MailboxRepository;
import onl.tesseract.srp.mail.domain.port.serverside.PostagePaymentPort;
import onl.tesseract.srp.mail.domain.port.serverside.SendableItemPort;
import onl.tesseract.srp.mail.domain.port.userside.MailAttachmentClaimService;
import onl.tesseract.srp.mail.domain.port.userside.MailDeletionService;
import onl.tesseract.srp.mail.domain.port.userside.MailExpirationService;
import onl.tesseract.srp.mail.domain.port.userside.MailPostageService;
import onl.tesseract.srp.mail.domain.port.userside.MailReadingService;
import onl.tesseract.srp.mail.domain.port.userside.MailSendingService;
import onl.tesseract.srp.mail.domain.port.userside.MailboxAccessService;
import onl.tesseract.srp.mail.domain.port.userside.MailboxPlacementService;
import onl.tesseract.srp.mail.domain.port.userside.SystemMailService;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Déclare les services du courrier, qui n'ont aucune annotation Spring, et démarre la suppression des lettres expirées. */
@Configuration
public class MailProvider {

    @Bean
    public MailSendingService mailSendingService(MailRepository mailRepository, MailInventoryPort mailInventoryPort,
                                                 SendableItemPort sendableItemPort, MailPostageService mailPostageService,
                                                 EventPublisher eventPublisher) {
        return new MailSendingService(mailRepository, mailInventoryPort, sendableItemPort, mailPostageService, eventPublisher,
                Clock.systemUTC());
    }

    @Bean
    public MailPostageService mailPostageService(MailConfigRepository mailConfigRepository, PostagePaymentPort postagePaymentPort) {
        return new MailPostageService(mailConfigRepository, postagePaymentPort);
    }

    @Bean
    public MailAttachmentClaimService mailAttachmentClaimService(MailRepository mailRepository, MailInventoryPort mailInventoryPort) {
        return new MailAttachmentClaimService(mailRepository, mailInventoryPort);
    }

    @Bean
    public SystemMailService systemMailService(MailRepository mailRepository, EventPublisher eventPublisher) {
        return new SystemMailService(mailRepository, eventPublisher, Clock.systemUTC());
    }

    @Bean
    public MailReadingService mailReadingService(MailRepository mailRepository) {
        return new MailReadingService(mailRepository);
    }

    @Bean
    public MailDeletionService mailDeletionService(MailRepository mailRepository) {
        return new MailDeletionService(mailRepository);
    }

    @Bean
    public MailExpirationService mailExpirationService(MailRepository mailRepository, MailConfigRepository mailConfigRepository) {
        return new MailExpirationService(mailRepository, mailConfigRepository, Clock.systemUTC());
    }

    @Bean
    public SmartInitializingSingleton mailStartup(MailExpirationTask mailExpirationTask) {
        return mailExpirationTask::start;
    }

    @Bean
    public MailboxAccessService mailboxAccessService(MailboxRepository mailboxRepository, CampementPort campementPort) {
        return new MailboxAccessService(mailboxRepository, campementPort);
    }

    @Bean
    public MailboxPlacementService mailboxPlacementService(MailboxRepository mailboxRepository,
                                                           MailboxAccessService mailboxAccessService, CampementPort campementPort) {
        return new MailboxPlacementService(mailboxRepository, mailboxAccessService, campementPort);
    }
}
