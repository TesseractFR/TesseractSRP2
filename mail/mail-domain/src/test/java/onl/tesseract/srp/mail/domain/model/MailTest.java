package onl.tesseract.srp.mail.domain.model;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MailTest {

    private static final PlayerId RECIPIENT = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId SENDER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final Instant SENT_AT = Instant.parse("2026-12-21T18:00:00Z");

    private static Mail createMail() {
        return Mail.create(RECIPIENT, new PlayerMailSender(SENDER), new MailSubject("Bonjour"), new MailBody("Ça va ?"), SENT_AT);
    }

    @Test
    void create_returnsAnUnreadMail() {
        // when
        Mail mail = createMail();

        // then
        assertTrue(mail.isUnread());
        assertEquals(MailStatus.UNREAD, mail.getStatus());
        assertEquals(SENT_AT, mail.getSentAt());
    }

    @Test
    void markRead_marksTheMailAsRead() {
        // given
        Mail mail = createMail();

        // when
        mail.markRead();

        // then
        assertFalse(mail.isUnread());
        assertEquals(MailStatus.READ, mail.getStatus());
    }

    @Test
    void markRead_keepsAReadMailRead() {
        // given
        Mail mail = createMail();
        mail.markRead();

        // when
        mail.markRead();

        // then
        assertEquals(MailStatus.READ, mail.getStatus());
    }

    @Test
    void isAddressedTo_isTrueOnlyForTheRecipient() {
        // given
        Mail mail = createMail();

        // when / then
        assertTrue(mail.isAddressedTo(RECIPIENT));
        assertFalse(mail.isAddressedTo(SENDER));
    }
}
