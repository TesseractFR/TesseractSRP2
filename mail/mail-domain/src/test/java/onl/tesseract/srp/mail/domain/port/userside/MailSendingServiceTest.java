package onl.tesseract.srp.mail.domain.port.userside;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;
import onl.tesseract.srp.mail.domain.model.attachment.MailAttachment;
import onl.tesseract.srp.mail.domain.model.event.MailReceivedEvent;
import onl.tesseract.srp.mail.domain.model.exception.AttachedItemsMissingException;
import onl.tesseract.srp.mail.domain.model.exception.ItemNotSendableException;
import onl.tesseract.srp.mail.domain.model.exception.NotEnoughMoneyForPostageException;
import onl.tesseract.srp.mail.domain.model.exception.SelfMailException;
import onl.tesseract.srp.mail.domain.model.exception.TooManyAttachmentsException;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSource;
import onl.tesseract.srp.mail.domain.port.serverside.MailConfigRepository;
import onl.tesseract.srp.mail.domain.port.serverside.MailInventoryPort;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;
import onl.tesseract.srp.mail.domain.port.serverside.PostagePaymentPort;
import onl.tesseract.srp.mail.domain.port.serverside.SendableItemPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Collections;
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

class MailSendingServiceTest {

    private static final PlayerId SENDER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId RECIPIENT = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final Instant NOW = Instant.parse("2026-12-21T18:00:00Z");
    private static final MailSubject SUBJECT = new MailSubject("Bonjour");
    private static final MailBody BODY = new MailBody("Ça va ?");

    private static final ItemSnapshot SWORD = new ItemSnapshot(new byte[]{1});
    private static final ItemSnapshot BREAD = new ItemSnapshot(new byte[]{2});

    private MailRepository mailRepository;
    private MailInventoryPort mailInventoryPort;
    private SendableItemPort sendableItemPort;
    private MailConfigRepository mailConfigRepository;
    private PostagePaymentPort postagePaymentPort;
    private EventPublisher eventPublisher;
    private MailSendingService mailSendingService;

    @BeforeEach
    void setUp() {
        mailRepository = mock(MailRepository.class);
        when(mailRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        mailInventoryPort = mock(MailInventoryPort.class);
        when(mailInventoryPort.hasItems(any(), any())).thenReturn(true);
        sendableItemPort = mock(SendableItemPort.class);
        when(sendableItemPort.isSendable(any())).thenReturn(true);
        mailConfigRepository = mock(MailConfigRepository.class);
        when(mailConfigRepository.getPostagePerAttachment()).thenReturn(MoneyValue.of(10));
        postagePaymentPort = mock(PostagePaymentPort.class);
        eventPublisher = mock(EventPublisher.class);
        mailSendingService = new MailSendingService(mailRepository, mailInventoryPort, sendableItemPort,
                new MailPostageService(mailConfigRepository, postagePaymentPort), eventPublisher, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void send_savesAnUnreadMailForTheRecipient() {
        // when
        mailSendingService.send(SENDER, RECIPIENT, SUBJECT, BODY, List.of());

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
        Mail mail = mailSendingService.send(SENDER, RECIPIENT, SUBJECT, BODY, List.of());

        // then
        InOrder inOrder = inOrder(mailRepository, eventPublisher);
        inOrder.verify(mailRepository).save(mail);
        inOrder.verify(eventPublisher).publish(new MailReceivedEvent(mail));
    }

    @Test
    void send_throwsWhenSenderIsRecipient() {
        // when / then
        assertThrows(SelfMailException.class, () -> mailSendingService.send(SENDER, SENDER, SUBJECT, BODY, List.of()));
        verify(mailRepository, never()).save(any());
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    void send_takesTheItemsFromTheSenderBeforeSavingTheMail() {
        // given
        List<ItemSnapshot> items = List.of(SWORD, BREAD);

        // when
        Mail mail = mailSendingService.send(SENDER, RECIPIENT, SUBJECT, BODY, items);

        // then
        assertEquals(items, mail.getAttachments().stream().map(MailAttachment::item).toList());
        InOrder inOrder = inOrder(mailInventoryPort, mailRepository);
        inOrder.verify(mailInventoryPort).take(SENDER, items);
        inOrder.verify(mailRepository).save(mail);
    }

    @Test
    void send_givesTheItemsAndThePostageBackWhenTheMailCannotBeSaved() {
        // given
        List<ItemSnapshot> items = List.of(SWORD, BREAD);
        doThrow(new IllegalStateException("base en panne")).when(mailRepository).save(any());

        // when / then
        assertThrows(IllegalStateException.class, () -> mailSendingService.send(SENDER, RECIPIENT, SUBJECT, BODY, items));
        verify(mailInventoryPort).give(SENDER, SWORD);
        verify(mailInventoryPort).give(SENDER, BREAD);
        verify(postagePaymentPort).refund(SENDER, MoneyValue.of(20));
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    void send_takesNothingWhenAnItemIsNotSendable() {
        // given
        List<ItemSnapshot> items = List.of(SWORD, BREAD);
        when(sendableItemPort.isSendable(BREAD)).thenReturn(false);

        // when / then
        assertThrows(ItemNotSendableException.class, () -> mailSendingService.send(SENDER, RECIPIENT, SUBJECT, BODY, items));
        verify(mailInventoryPort, never()).take(any(), any());
        verify(mailRepository, never()).save(any());
    }

    @Test
    void send_takesNothingWhenTheSenderNoLongerHasTheItems() {
        // given
        List<ItemSnapshot> items = List.of(SWORD);
        when(mailInventoryPort.hasItems(SENDER, items)).thenReturn(false);

        // when / then
        assertThrows(AttachedItemsMissingException.class, () -> mailSendingService.send(SENDER, RECIPIENT, SUBJECT, BODY, items));
        verify(postagePaymentPort, never()).withdraw(any(), any());
        verify(mailInventoryPort, never()).take(any(), any());
        verify(mailRepository, never()).save(any());
    }

    @Test
    void send_chargesThePostageOfEachItemBeforeTakingThem() {
        // given
        List<ItemSnapshot> items = List.of(SWORD, BREAD, BREAD);

        // when
        mailSendingService.send(SENDER, RECIPIENT, SUBJECT, BODY, items);

        // then
        InOrder inOrder = inOrder(postagePaymentPort, mailInventoryPort);
        inOrder.verify(postagePaymentPort).withdraw(SENDER, MoneyValue.of(30));
        inOrder.verify(mailInventoryPort).take(SENDER, items);
        verify(postagePaymentPort, never()).refund(any(), any());
    }

    @Test
    void send_takesNothingWhenTheSenderCannotPayThePostage() {
        // given
        List<ItemSnapshot> items = List.of(SWORD);
        MoneyValue postage = MoneyValue.of(10);
        doThrow(new NotEnoughMoneyForPostageException(SENDER, postage)).when(postagePaymentPort).withdraw(SENDER, postage);

        // when / then
        assertThrows(NotEnoughMoneyForPostageException.class, () -> mailSendingService.send(SENDER, RECIPIENT, SUBJECT, BODY, items));
        verify(mailInventoryPort, never()).take(any(), any());
        verify(mailRepository, never()).save(any());
        verify(postagePaymentPort, never()).refund(any(), any());
    }

    @Test
    void send_refundsThePostageWhenTheItemsCannotBeTaken() {
        // given
        List<ItemSnapshot> items = List.of(SWORD);
        doThrow(new IllegalStateException("joueur déconnecté")).when(mailInventoryPort).take(SENDER, items);

        // when / then
        assertThrows(IllegalStateException.class, () -> mailSendingService.send(SENDER, RECIPIENT, SUBJECT, BODY, items));
        verify(postagePaymentPort).refund(SENDER, MoneyValue.of(10));
        verify(mailRepository, never()).save(any());
    }

    @Test
    void send_isFreeWithoutItems() {
        // when
        mailSendingService.send(SENDER, RECIPIENT, SUBJECT, BODY, List.of());

        // then
        verify(postagePaymentPort, never()).withdraw(any(), any());
    }

    @Test
    void send_isFreeWhenThePostageIsZero() {
        // given
        when(mailConfigRepository.getPostagePerAttachment()).thenReturn(MoneyValue.of(0));

        // when
        mailSendingService.send(SENDER, RECIPIENT, SUBJECT, BODY, List.of(SWORD));

        // then
        verify(postagePaymentPort, never()).withdraw(any(), any());
    }

    @Test
    void send_takesNothingWhenThereAreTooManyItems() {
        // given
        List<ItemSnapshot> items = Collections.nCopies(Mail.MAX_ATTACHMENTS + 1, SWORD);

        // when / then
        assertThrows(TooManyAttachmentsException.class, () -> mailSendingService.send(SENDER, RECIPIENT, SUBJECT, BODY, items));
        verify(mailInventoryPort, never()).take(any(), any());
    }

    @Test
    void sendAsStaff_signsAsTheServerAndTakesTheItemsFromTheWriter() {
        // given
        List<ItemSnapshot> items = List.of(SWORD, BREAD);

        // when
        Mail mail = mailSendingService.sendAsStaff(SENDER, RECIPIENT, SUBJECT, BODY, items);

        // then
        assertTrue(mail.isAddressedTo(RECIPIENT));
        assertEquals(new SystemMailSender(SystemMailSource.STAFF), mail.getSender());
        assertEquals(items, mail.getAttachments().stream().map(MailAttachment::item).toList());
        InOrder inOrder = inOrder(mailInventoryPort, mailRepository, eventPublisher);
        inOrder.verify(mailInventoryPort).take(SENDER, items);
        inOrder.verify(mailRepository).save(mail);
        inOrder.verify(eventPublisher).publish(new MailReceivedEvent(mail));
        verify(postagePaymentPort, never()).withdraw(any(), any());
    }

    @Test
    void sendAsStaff_givesTheItemsBackWithoutRefundWhenTheMailCannotBeSaved() {
        // given
        List<ItemSnapshot> items = List.of(SWORD);
        doThrow(new IllegalStateException("base en panne")).when(mailRepository).save(any());

        // when / then
        assertThrows(IllegalStateException.class,
                () -> mailSendingService.sendAsStaff(SENDER, RECIPIENT, SUBJECT, BODY, items));
        verify(mailInventoryPort).give(SENDER, SWORD);
        verify(postagePaymentPort, never()).refund(any(), any());
    }

    @Test
    void sendAsStaff_takesNothingWhenAnItemIsNotSendable() {
        // given
        List<ItemSnapshot> items = List.of(BREAD);
        when(sendableItemPort.isSendable(BREAD)).thenReturn(false);

        // when / then
        assertThrows(ItemNotSendableException.class,
                () -> mailSendingService.sendAsStaff(SENDER, RECIPIENT, SUBJECT, BODY, items));
        verify(mailInventoryPort, never()).take(any(), any());
        verify(mailRepository, never()).save(any());
    }

    @Test
    void sendAsStaff_letsTheWriterWriteToThemselves() {
        // when
        Mail mail = mailSendingService.sendAsStaff(SENDER, SENDER, SUBJECT, BODY, List.of());

        // then
        verify(mailRepository).save(mail);
    }

    @Test
    void canSend_followsTheForbiddenItems() {
        // given
        when(sendableItemPort.isSendable(BREAD)).thenReturn(false);

        // when / then
        assertTrue(mailSendingService.canSend(SWORD));
        assertFalse(mailSendingService.canSend(BREAD));
    }
}
