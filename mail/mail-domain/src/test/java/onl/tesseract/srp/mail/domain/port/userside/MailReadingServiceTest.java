package onl.tesseract.srp.mail.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;
import onl.tesseract.srp.mail.domain.model.exception.MailNotOwnedException;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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

    @Test
    void read_marksTheMailAsReadAndSavesIt() {
        // given
        Mail mail = mailTo(RECIPIENT);
        when(mailRepository.getById(mail.getId())).thenReturn(mail);

        // when
        Mail readMail = mailReadingService.read(RECIPIENT, mail.getId());

        // then
        assertFalse(readMail.isUnread());
        verify(mailRepository).save(mail);
    }

    @Test
    void read_doesNotSaveAMailAlreadyRead() {
        // given
        Mail mail = mailTo(RECIPIENT);
        mail.markRead();
        when(mailRepository.getById(mail.getId())).thenReturn(mail);

        // when
        mailReadingService.read(RECIPIENT, mail.getId());

        // then
        verify(mailRepository, never()).save(any());
    }

    @Test
    void read_throwsWhenTheMailIsAddressedToAnotherPlayer() {
        // given
        Mail mail = mailTo(SENDER);
        when(mailRepository.getById(mail.getId())).thenReturn(mail);

        // when / then
        assertThrows(MailNotOwnedException.class, () -> mailReadingService.read(RECIPIENT, mail.getId()));
        verify(mailRepository, never()).save(any());
    }

    @Test
    void countUnread_countsOnlyTheMailsNotOpenedYet() {
        // given
        Mail readMail = mailTo(RECIPIENT);
        readMail.markRead();
        when(mailRepository.findMailsByRecipient(RECIPIENT)).thenReturn(List.of(mailTo(RECIPIENT), readMail, mailTo(RECIPIENT)));

        // when
        int unreadCount = mailReadingService.countUnread(RECIPIENT);

        // then
        assertEquals(2, unreadCount);
    }

    @Test
    void countUnclaimedAttachments_addsTheItemsOfEveryMail() {
        // given
        Mail mailWithItems = Mail.create(RECIPIENT, new PlayerMailSender(SENDER), new MailSubject("Cadeau"), new MailBody(""),
                Instant.parse("2026-12-21T18:00:00Z"),
                List.of(new ItemSnapshot(new byte[]{1}), new ItemSnapshot(new byte[]{2})));
        when(mailRepository.findMailsByRecipient(RECIPIENT)).thenReturn(List.of(mailWithItems, mailTo(RECIPIENT)));

        // when
        int attachmentCount = mailReadingService.countUnclaimedAttachments(RECIPIENT);

        // then
        assertEquals(2, attachmentCount);
    }
}
