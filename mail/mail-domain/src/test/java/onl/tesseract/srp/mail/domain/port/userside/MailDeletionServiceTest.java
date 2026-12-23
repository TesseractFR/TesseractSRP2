package onl.tesseract.srp.mail.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;
import onl.tesseract.srp.mail.domain.model.exception.MailHasUnclaimedAttachmentsException;
import onl.tesseract.srp.mail.domain.model.exception.MailNotOwnedException;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MailDeletionServiceTest {

    private static final PlayerId RECIPIENT = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId SENDER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));

    private MailRepository mailRepository;
    private MailDeletionService mailDeletionService;

    @BeforeEach
    void setUp() {
        mailRepository = mock(MailRepository.class);
        mailDeletionService = new MailDeletionService(mailRepository);
    }

    private static Mail mailTo(PlayerId recipient) {
        return Mail.create(recipient, new PlayerMailSender(SENDER), new MailSubject("Bonjour"), new MailBody("Ça va ?"),
                Instant.parse("2026-12-21T18:00:00Z"));
    }

    @Test
    void delete_removesTheMailOfThePlayer() {
        // given
        Mail mail = mailTo(RECIPIENT);
        when(mailRepository.getById(mail.getId())).thenReturn(mail);

        // when
        mailDeletionService.delete(RECIPIENT, mail.getId());

        // then
        verify(mailRepository).deleteById(mail.getId());
    }

    @Test
    void delete_throwsWhenTheMailIsAddressedToAnotherPlayer() {
        // given
        Mail mail = mailTo(SENDER);
        when(mailRepository.getById(mail.getId())).thenReturn(mail);

        // when / then
        assertThrows(MailNotOwnedException.class, () -> mailDeletionService.delete(RECIPIENT, mail.getId()));
        verify(mailRepository, never()).deleteById(any());
    }

    @Test
    void delete_throwsWhenTheMailStillHasItems() {
        // given
        Mail mail = Mail.create(RECIPIENT, new PlayerMailSender(SENDER), new MailSubject("Cadeau"), new MailBody(""),
                Instant.parse("2026-12-21T18:00:00Z"), List.of(new ItemSnapshot(new byte[]{1})));
        when(mailRepository.getById(mail.getId())).thenReturn(mail);

        // when / then
        assertThrows(MailHasUnclaimedAttachmentsException.class, () -> mailDeletionService.delete(RECIPIENT, mail.getId()));
        verify(mailRepository, never()).deleteById(any());
    }
}
