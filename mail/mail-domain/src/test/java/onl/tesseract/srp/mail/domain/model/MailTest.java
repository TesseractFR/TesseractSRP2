package onl.tesseract.srp.mail.domain.model;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;
import onl.tesseract.srp.mail.domain.model.attachment.MailAttachment;
import onl.tesseract.srp.mail.domain.model.exception.MailAttachmentNotFoundException;
import onl.tesseract.srp.mail.domain.model.exception.MailNotOwnedException;
import onl.tesseract.srp.mail.domain.model.exception.TooManyAttachmentsException;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MailTest {

    private static final PlayerId RECIPIENT = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId SENDER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final Instant SENT_AT = Instant.parse("2026-12-21T18:00:00Z");

    private static final ItemSnapshot SWORD = new ItemSnapshot(new byte[]{1});

    private static Mail createMail(List<ItemSnapshot> items) {
        return Mail.create(RECIPIENT, new PlayerMailSender(SENDER), new MailSubject("Bonjour"), new MailBody(""), SENT_AT, items);
    }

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

    @Test
    void checkAddressedTo_throwsForAnotherPlayer() {
        // given
        Mail mail = createMail();

        // when / then
        assertDoesNotThrow(() -> mail.checkAddressedTo(RECIPIENT));
        assertThrows(MailNotOwnedException.class, () -> mail.checkAddressedTo(SENDER));
    }

    @Test
    void create_hasNoAttachmentByDefault() {
        // when / then
        assertFalse(createMail().hasUnclaimedAttachments());
        assertEquals(List.of(), createMail().getAttachments());
    }

    @Test
    void create_throwsWhenThereAreTooManyItems() {
        // given
        List<ItemSnapshot> tooManyItems = Collections.nCopies(Mail.MAX_ATTACHMENTS + 1, SWORD);

        // when / then
        assertDoesNotThrow(() -> createMail(Collections.nCopies(Mail.MAX_ATTACHMENTS, SWORD)));
        assertThrows(TooManyAttachmentsException.class, () -> createMail(tooManyItems));
    }

    @Test
    void removeAttachment_removesOnlyOneOfTwoIdenticalItems() {
        // given
        Mail mail = createMail(List.of(SWORD, SWORD));
        MailAttachment first = mail.getAttachments().getFirst();
        MailAttachment second = mail.getAttachments().getLast();

        // when
        ItemSnapshot removedItem = mail.removeAttachment(first.id());

        // then
        assertEquals(SWORD, removedItem);
        assertEquals(List.of(second), mail.getAttachments());
        assertTrue(mail.hasUnclaimedAttachments());
    }

    @Test
    void removeAttachment_throwsWhenTheItemWasAlreadyRemoved() {
        // given
        Mail mail = createMail(List.of(SWORD));
        MailAttachment attachment = mail.getAttachments().getFirst();
        mail.removeAttachment(attachment.id());

        // when / then
        assertThrows(MailAttachmentNotFoundException.class, () -> mail.removeAttachment(attachment.id()));
        assertFalse(mail.hasUnclaimedAttachments());
    }
}
