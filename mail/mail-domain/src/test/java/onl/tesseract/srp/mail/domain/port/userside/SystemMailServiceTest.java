package onl.tesseract.srp.mail.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;
import onl.tesseract.srp.mail.domain.model.attachment.MailAttachment;
import onl.tesseract.srp.mail.domain.model.event.MailReceivedEvent;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSource;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SystemMailServiceTest {

    private static final PlayerId RECIPIENT = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final Instant NOW = Instant.parse("2026-12-23T12:00:00Z");
    private static final MailSubject SUBJECT = new MailSubject("Maintenance");
    private static final MailBody BODY = new MailBody("Le serveur redémarre ce soir.");

    private MailRepository mailRepository;
    private EventPublisher eventPublisher;
    private SystemMailService systemMailService;

    @BeforeEach
    void setUp() {
        mailRepository = mock(MailRepository.class);
        when(mailRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        eventPublisher = mock(EventPublisher.class);
        systemMailService = new SystemMailService(mailRepository, eventPublisher, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void send_createsAnUnreadMailFromTheServer() {
        // when
        Mail mail = systemMailService.send(RECIPIENT, SystemMailSource.STAFF, SUBJECT, BODY);

        // then
        assertTrue(mail.isAddressedTo(RECIPIENT));
        assertEquals(new SystemMailSender(SystemMailSource.STAFF), mail.getSender());
        assertEquals(SUBJECT, mail.getSubject());
        assertEquals(BODY, mail.getBody());
        assertEquals(NOW, mail.getSentAt());
        assertTrue(mail.isUnread());
    }

    @Test
    void send_publishesMailReceivedOnceTheMailIsSaved() {
        // when
        Mail mail = systemMailService.send(RECIPIENT, SystemMailSource.STAFF, SUBJECT, BODY);

        // then
        InOrder inOrder = inOrder(mailRepository, eventPublisher);
        inOrder.verify(mailRepository).save(mail);
        inOrder.verify(eventPublisher).publish(new MailReceivedEvent(mail));
    }

    @Test
    void send_attachesTheGivenItems() {
        // given
        ItemSnapshot reward = new ItemSnapshot(new byte[]{1});

        // when
        Mail mail = systemMailService.send(RECIPIENT, SystemMailSource.STAFF, SUBJECT, BODY, List.of(reward));

        // then
        assertEquals(List.of(reward), mail.getAttachments().stream().map(MailAttachment::item).toList());
    }
}
