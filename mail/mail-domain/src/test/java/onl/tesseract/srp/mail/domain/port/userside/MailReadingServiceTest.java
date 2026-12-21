package onl.tesseract.srp.mail.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MailReadingServiceTest {

    private static final PlayerId RECIPIENT = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId SENDER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));

    private MailRepository mailRepository;
    private MailReadingService mailReadingService;

    @BeforeEach
    void setUp() {
        mailRepository = mock(MailRepository.class);
        mailReadingService = new MailReadingService(mailRepository);
    }

    private static Mail mailTo(PlayerId recipient) {
        return Mail.create(recipient, new PlayerMailSender(SENDER), new MailSubject("Bonjour"), new MailBody("Ça va ?"),
                Instant.parse("2026-12-21T18:00:00Z"));
    }

    @Test
    void findMailsByRecipient_returnsTheMailsOfThePlayer() {
        // given
        List<Mail> mails = List.of(mailTo(RECIPIENT), mailTo(RECIPIENT));
        when(mailRepository.findMailsByRecipient(RECIPIENT)).thenReturn(mails);

        // when
        List<Mail> foundMails = mailReadingService.findMailsByRecipient(RECIPIENT);

        // then
        assertEquals(mails, foundMails);
    }
}
