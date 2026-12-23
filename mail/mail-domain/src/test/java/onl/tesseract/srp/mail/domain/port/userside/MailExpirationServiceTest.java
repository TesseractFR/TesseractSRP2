package onl.tesseract.srp.mail.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailExpirationReport;
import onl.tesseract.srp.mail.domain.model.MailId;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;
import onl.tesseract.srp.mail.domain.model.sender.MailSender;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSource;
import onl.tesseract.srp.mail.domain.port.serverside.MailConfigRepository;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MailExpirationServiceTest {

    private static final PlayerId RECIPIENT = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final MailSender PLAYER = new PlayerMailSender(new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002")));
    private static final MailSender STAFF = new SystemMailSender(SystemMailSource.STAFF);
    private static final Duration LIFETIME = Duration.ofDays(90);
    private static final Instant NOW = Instant.parse("2027-03-25T12:00:00Z");
    private static final Instant JUST_EXPIRED = NOW.minus(LIFETIME).minusSeconds(1);
    private static final Instant NOT_YET_EXPIRED = NOW.minus(LIFETIME).plusSeconds(1);
    private static final ItemSnapshot SWORD = new ItemSnapshot(new byte[]{1});

    private final List<Mail> storedMails = new ArrayList<>();
    private MailRepository mailRepository;
    private MailExpirationService mailExpirationService;

    @BeforeEach
    void setUp() {
        mailRepository = mock(MailRepository.class);
        when(mailRepository.findMailIdsSentBefore(any())).thenAnswer(invocation -> storedMails.stream()
                .filter(mail -> mail.getSentAt().isBefore(invocation.getArgument(0)))
                .map(Mail::getId)
                .toList());
        MailConfigRepository mailConfigRepository = mock(MailConfigRepository.class);
        when(mailConfigRepository.getMailLifetime()).thenReturn(LIFETIME);
        mailExpirationService = new MailExpirationService(mailRepository, mailConfigRepository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private MailId storeMail(MailSender sender, Instant sentAt, ItemSnapshot... items) {
        Mail mail = Mail.create(RECIPIENT, sender, new MailSubject("Bonjour"), new MailBody(""), sentAt, List.of(items));
        storedMails.add(mail);
        return mail.getId();
    }

    @Test
    void deleteExpiredMails_deletesOnlyTheMailsOlderThanTheLifetime() {
        // given
        MailId expiredMail = storeMail(PLAYER, JUST_EXPIRED);
        MailId recentMail = storeMail(PLAYER, NOT_YET_EXPIRED);

        // when
        MailExpirationReport report = mailExpirationService.deleteExpiredMails();

        // then
        assertEquals(new MailExpirationReport(1, List.of()), report);
        verify(mailRepository).deleteById(expiredMail);
        verify(mailRepository, never()).deleteById(recentMail);
    }

    @Test
    void deleteExpiredMails_destroysTheUnclaimedItemsWhoeverSentTheMail() {
        // given
        MailId playerMail = storeMail(PLAYER, JUST_EXPIRED, SWORD);
        MailId staffMail = storeMail(STAFF, JUST_EXPIRED, SWORD);

        // when
        MailExpirationReport report = mailExpirationService.deleteExpiredMails();

        // then
        assertEquals(2, report.deletedCount());
        verify(mailRepository).deleteById(playerMail);
        verify(mailRepository).deleteById(staffMail);
        verify(mailRepository, never()).save(any());
    }

    @Test
    void deleteExpiredMails_continuesAfterAFailure() {
        // given
        MailId failingMail = storeMail(PLAYER, JUST_EXPIRED);
        MailId otherMail = storeMail(PLAYER, JUST_EXPIRED);
        RuntimeException failure = new IllegalStateException("base en panne");
        doThrow(failure).when(mailRepository).deleteById(failingMail);

        // when
        MailExpirationReport report = mailExpirationService.deleteExpiredMails();

        // then
        assertEquals(new MailExpirationReport(1, List.of(failure)), report);
        verify(mailRepository).deleteById(otherMail);
    }

    @Test
    void getExpirationDate_addsTheLifetimeToTheSendingDate() {
        // given
        Mail mail = Mail.create(RECIPIENT, PLAYER, new MailSubject("Bonjour"), new MailBody(""), NOW);

        // when / then
        assertEquals(Instant.parse("2027-06-23T12:00:00Z"), mailExpirationService.getExpirationDate(mail));
    }
}
