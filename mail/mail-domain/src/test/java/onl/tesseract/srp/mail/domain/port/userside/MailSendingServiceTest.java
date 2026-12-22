package onl.tesseract.srp.mail.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.event.MailReceivedEvent;
import onl.tesseract.srp.mail.domain.model.exception.SelfMailException;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MailSendingServiceTest {

    private static final PlayerId SENDER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId RECIPIENT = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final Instant NOW = Instant.parse("2026-12-21T18:00:00Z");
    private static final MailSubject SUBJECT = new MailSubject("Bonjour");
    private static final MailBody BODY = new MailBody("Ça va ?");

    private MailRepository mailRepository;
    private EventPublisher eventPublisher;
    private MailSendingService mailSendingService;

    @BeforeEach
    void setUp() {
        mailRepository = mock(MailRepository.class);
        when(mailRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        eventPublisher = mock(EventPublisher.class);
        mailSendingService = new MailSendingService(mailRepository, eventPublisher, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void send_savesAnUnreadMailForTheRecipient() {
        // when
        mailSendingService.send(SENDER, RECIPIENT, SUBJECT, BODY);

        // then
        ArgumentCaptor<Mail> savedMail = ArgumentCaptor.forClass(Mail.class);
        verify(mailRepository).save(savedMail.capture());
        Mail mail = savedMail.getValue();
        assertTrue(mail.isAddressedTo(RECIPIENT));
        assertEquals(new PlayerMailSender(SENDER), mail.getSender());
        assertEquals(SUBJECT, mail.getSubject());
        assertEquals(BODY, mail.getBody());
        assertEquals(NOW, mail.getSentAt());
        assertTrue(mail.isUnread());
    }

    @Test
    void send_publishesMailReceivedOnceTheMailIsSaved() {
        // when
        Mail mail = mailSendingService.send(SENDER, RECIPIENT, SUBJECT, BODY);

        // then
        InOrder inOrder = inOrder(mailRepository, eventPublisher);
        inOrder.verify(mailRepository).save(mail);
        inOrder.verify(eventPublisher).publish(new MailReceivedEvent(mail));
    }

    @Test
    void send_throwsWhenSenderIsRecipient() {
        // when / then
        assertThrows(SelfMailException.class, () -> mailSendingService.send(SENDER, SENDER, SUBJECT, BODY));
        verify(mailRepository, never()).save(any());
        verify(eventPublisher, never()).publish(any());
    }
}
