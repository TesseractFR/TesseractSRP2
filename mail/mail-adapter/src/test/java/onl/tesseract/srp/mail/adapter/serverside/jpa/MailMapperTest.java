package onl.tesseract.srp.mail.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSource;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MailMapperTest {

    private static final PlayerId RECIPIENT = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId SENDER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));

    private final MailMapper mailMapper = new MailMapper();

    @Test
    void toDomain_restoresTheMailGivenToToEntity() {
        // given
        Mail mail = Mail.create(RECIPIENT, new PlayerMailSender(SENDER), new MailSubject("Bonjour"), new MailBody("Ça va ?"),
                Instant.parse("2026-12-22T10:00:00Z"));
        mail.markRead();

        // when
        Mail restoredMail = mailMapper.toDomain(mailMapper.toEntity(mail));

        // then
        assertEquals(mail.getId(), restoredMail.getId());
        assertEquals(RECIPIENT, restoredMail.getRecipient());
        assertEquals(mail.getSender(), restoredMail.getSender());
        assertEquals(mail.getSubject(), restoredMail.getSubject());
        assertEquals(mail.getBody(), restoredMail.getBody());
        assertEquals(mail.getSentAt(), restoredMail.getSentAt());
        assertEquals(mail.getStatus(), restoredMail.getStatus());
    }

    @Test
    void toDomain_restoresTheServerAsSender() {
        // given
        Mail mail = Mail.create(RECIPIENT, new SystemMailSender(SystemMailSource.STAFF), new MailSubject("Maintenance"),
                new MailBody(""), Instant.parse("2026-12-23T12:00:00Z"));

        // when
        Mail restoredMail = mailMapper.toDomain(mailMapper.toEntity(mail));

        // then
        assertEquals(mail.getSender(), restoredMail.getSender());
    }

    @Test
    void toDomain_restoresTheAttachmentsInOrder() {
        // given
        Mail mail = Mail.create(RECIPIENT, new PlayerMailSender(SENDER), new MailSubject("Cadeau"), new MailBody(""),
                Instant.parse("2026-12-23T12:00:00Z"), List.of(new ItemSnapshot(new byte[]{1}), new ItemSnapshot(new byte[]{2})));

        // when
        Mail restoredMail = mailMapper.toDomain(mailMapper.toEntity(mail));

        // then
        assertEquals(mail.getAttachments(), restoredMail.getAttachments());
    }
}
