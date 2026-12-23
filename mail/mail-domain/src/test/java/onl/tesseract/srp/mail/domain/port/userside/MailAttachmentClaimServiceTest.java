package onl.tesseract.srp.mail.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;
import onl.tesseract.srp.mail.domain.model.attachment.MailAttachmentId;
import onl.tesseract.srp.mail.domain.model.exception.MailAttachmentNotFoundException;
import onl.tesseract.srp.mail.domain.model.exception.MailNotOwnedException;
import onl.tesseract.srp.mail.domain.model.exception.NotEnoughInventorySpaceException;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import onl.tesseract.srp.mail.domain.port.serverside.MailInventoryPort;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MailAttachmentClaimServiceTest {

    private static final PlayerId RECIPIENT = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId SENDER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final ItemSnapshot SWORD = new ItemSnapshot(new byte[]{1});
    private static final ItemSnapshot BREAD = new ItemSnapshot(new byte[]{2});

    private MailRepository mailRepository;
    private MailInventoryPort mailInventoryPort;
    private MailAttachmentClaimService mailAttachmentClaimService;

    @BeforeEach
    void setUp() {
        mailRepository = mock(MailRepository.class);
        mailInventoryPort = mock(MailInventoryPort.class);
        mailAttachmentClaimService = new MailAttachmentClaimService(mailRepository, mailInventoryPort);
    }

    private Mail storedMail(ItemSnapshot... items) {
        Mail mail = Mail.create(RECIPIENT, new PlayerMailSender(SENDER), new MailSubject("Bonjour"), new MailBody(""),
                Instant.parse("2026-12-23T18:00:00Z"), List.of(items));
        when(mailRepository.getById(mail.getId())).thenReturn(mail);
        return mail;
    }

    @Test
    void claim_removesTheItemFromTheSavedMailBeforeGivingIt() {
        // given
        Mail mail = storedMail(SWORD);
        when(mailInventoryPort.hasSpaceFor(RECIPIENT, SWORD)).thenReturn(true);

        // when
        Mail updatedMail = mailAttachmentClaimService.claim(RECIPIENT, mail.getId(), mail.getAttachments().getFirst().id());

        // then
        assertFalse(updatedMail.hasUnclaimedAttachments());
        InOrder inOrder = inOrder(mailRepository, mailInventoryPort);
        inOrder.verify(mailRepository).save(mail);
        inOrder.verify(mailInventoryPort).give(RECIPIENT, SWORD);
    }

    @Test
    void claim_keepsTheItemInTheMailWhenTheMailCannotBeSaved() {
        // given
        Mail mail = storedMail(SWORD);
        MailAttachmentId attachmentId = mail.getAttachments().getFirst().id();
        when(mailInventoryPort.hasSpaceFor(RECIPIENT, SWORD)).thenReturn(true);
        doThrow(new IllegalStateException("base en panne")).when(mailRepository).save(mail);

        // when / then
        assertThrows(IllegalStateException.class, () -> mailAttachmentClaimService.claim(RECIPIENT, mail.getId(), attachmentId));
        assertEquals(SWORD, mail.getAttachment(attachmentId).item());
        verify(mailInventoryPort, never()).give(any(), any());
    }

    @Test
    void claim_throwsWhenTheItemWasAlreadyClaimed() {
        // given
        Mail mail = storedMail(SWORD);
        MailAttachmentId attachmentId = mail.getAttachments().getFirst().id();
        when(mailInventoryPort.hasSpaceFor(RECIPIENT, SWORD)).thenReturn(true);
        mailAttachmentClaimService.claim(RECIPIENT, mail.getId(), attachmentId);

        // when / then
        assertThrows(MailAttachmentNotFoundException.class,
                () -> mailAttachmentClaimService.claim(RECIPIENT, mail.getId(), attachmentId));
        verify(mailInventoryPort).give(RECIPIENT, SWORD);
    }

    @Test
    void claim_keepsTheItemInTheMailWhenTheInventoryIsFull() {
        // given
        Mail mail = storedMail(SWORD);
        MailAttachmentId attachmentId = mail.getAttachments().getFirst().id();

        // when / then
        assertThrows(NotEnoughInventorySpaceException.class,
                () -> mailAttachmentClaimService.claim(RECIPIENT, mail.getId(), attachmentId));
        assertTrue(mail.hasUnclaimedAttachments());
        verify(mailRepository, never()).save(any());
    }

    @Test
    void claim_throwsWhenTheMailIsAddressedToAnotherPlayer() {
        // given
        Mail mail = storedMail(SWORD);
        MailAttachmentId attachmentId = mail.getAttachments().getFirst().id();

        // when / then
        assertThrows(MailNotOwnedException.class, () -> mailAttachmentClaimService.claim(SENDER, mail.getId(), attachmentId));
        verify(mailInventoryPort, never()).give(any(), any());
    }

    @Test
    void claimAll_givesTheItemsThatFitAndKeepsTheOthers() {
        // given
        Mail mail = storedMail(SWORD, BREAD);
        when(mailInventoryPort.hasSpaceFor(RECIPIENT, BREAD)).thenReturn(true);

        // when
        Mail updatedMail = mailAttachmentClaimService.claimAll(RECIPIENT, mail.getId());

        // then
        assertEquals(1, updatedMail.getAttachments().size());
        assertEquals(SWORD, updatedMail.getAttachments().getFirst().item());
        verify(mailInventoryPort).give(RECIPIENT, BREAD);
        verify(mailInventoryPort, never()).give(RECIPIENT, SWORD);
    }

    @Test
    void claimAll_throwsWhenTheMailIsAddressedToAnotherPlayer() {
        // given
        Mail mail = storedMail(SWORD);

        // when / then
        assertThrows(MailNotOwnedException.class, () -> mailAttachmentClaimService.claimAll(SENDER, mail.getId()));
        verify(mailInventoryPort, never()).give(any(), any());
    }

    @Test
    void claimAll_givesTheItemsOfEveryMailOfThePlayer() {
        // given
        List<Mail> mails = List.of(storedMail(SWORD), storedMail(), storedMail(BREAD));
        when(mailRepository.findMailsByRecipient(RECIPIENT)).thenReturn(mails);
        when(mailInventoryPort.hasSpaceFor(any(), any())).thenReturn(true);

        // when
        int claimedCount = mailAttachmentClaimService.claimAll(RECIPIENT);

        // then
        assertEquals(2, claimedCount);
        verify(mailInventoryPort).give(RECIPIENT, SWORD);
        verify(mailInventoryPort).give(RECIPIENT, BREAD);
    }
}
