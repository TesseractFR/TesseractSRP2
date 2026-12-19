package onl.tesseract.srp.player.domain.port.userside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.domain.model.exception.MailboxItemNotFoundException;
import onl.tesseract.srp.player.domain.model.exception.NotEnoughInventorySpaceException;
import onl.tesseract.srp.player.domain.model.mailbox.MailboxItem;
import onl.tesseract.srp.player.domain.model.mailbox.MailboxItemId;
import onl.tesseract.srp.player.domain.model.mailbox.SerializedItem;
import onl.tesseract.srp.player.domain.port.serverside.ItemReceptionPort;
import onl.tesseract.srp.player.domain.port.serverside.MailboxItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MailboxRetrievalServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final MailboxItem TITANIUM = new MailboxItem(new MailboxItemId(1), PLAYER, new SerializedItem("titane"));
    private static final MailboxItem SCROLL = new MailboxItem(new MailboxItemId(2), PLAYER, new SerializedItem("parchemin"));

    private MailboxItemRepository mailboxItemRepository;
    private ItemReceptionPort itemReceptionPort;
    private MailboxRetrievalService mailboxRetrievalService;

    @BeforeEach
    void setUp() {
        mailboxItemRepository = mock(MailboxItemRepository.class);
        itemReceptionPort = mock(ItemReceptionPort.class);
        mailboxRetrievalService = new MailboxRetrievalService(mailboxItemRepository, itemReceptionPort);
        when(mailboxItemRepository.getById(TITANIUM.id())).thenReturn(TITANIUM);
    }

    @Test
    void retrieve_removesTheItemFromTheMailboxThenGivesIt() {
        // given
        when(itemReceptionPort.hasSpaceFor(PLAYER, TITANIUM.item())).thenReturn(true);

        // when
        mailboxRetrievalService.retrieve(TITANIUM.id());

        // then
        InOrder order = inOrder(mailboxItemRepository, itemReceptionPort);
        order.verify(mailboxItemRepository).deleteById(TITANIUM.id());
        order.verify(itemReceptionPort).give(PLAYER, TITANIUM.item());
    }

    @Test
    void retrieve_throwsAndKeepsTheItemWhenTheInventoryIsFull() {
        // given
        MailboxItemId titaniumId = TITANIUM.id();

        // when / then
        assertThrows(NotEnoughInventorySpaceException.class, () -> mailboxRetrievalService.retrieve(titaniumId));
        verify(mailboxItemRepository, never()).deleteById(any());
        verify(itemReceptionPort, never()).give(any(), any());
    }

    @Test
    void retrieve_throwsForAnItemAlreadyRetrieved() {
        // given
        MailboxItemId retrievedItemId = new MailboxItemId(3);
        when(mailboxItemRepository.getById(retrievedItemId)).thenThrow(new MailboxItemNotFoundException(retrievedItemId));

        // when / then
        assertThrows(MailboxItemNotFoundException.class, () -> mailboxRetrievalService.retrieve(retrievedItemId));
        verify(itemReceptionPort, never()).give(any(), any());
    }

    @Test
    void retrieveAll_givesOnlyTheItemsThatFit() {
        // given
        when(mailboxItemRepository.findItemsByOwner(PLAYER)).thenReturn(List.of(TITANIUM, SCROLL));
        when(itemReceptionPort.hasSpaceFor(PLAYER, SCROLL.item())).thenReturn(true);

        // when
        int retrievedCount = mailboxRetrievalService.retrieveAll(PLAYER);

        // then
        assertEquals(1, retrievedCount);
        verify(mailboxItemRepository).deleteById(SCROLL.id());
        verify(itemReceptionPort).give(PLAYER, SCROLL.item());
        verify(mailboxItemRepository, never()).deleteById(TITANIUM.id());
        verify(itemReceptionPort, never()).give(PLAYER, TITANIUM.item());
    }

    @Test
    void findItemsByOwner_returnsTheItemsOfThePlayer() {
        // given
        when(mailboxItemRepository.findItemsByOwner(PLAYER)).thenReturn(List.of(TITANIUM, SCROLL));

        // when / then
        assertEquals(List.of(TITANIUM, SCROLL), mailboxRetrievalService.findItemsByOwner(PLAYER));
    }

    @Test
    void countItems_returnsTheNumberOfItemsOfThePlayer() {
        // given
        when(mailboxItemRepository.findItemsByOwner(PLAYER)).thenReturn(List.of(TITANIUM, SCROLL));

        // when / then
        assertEquals(2, mailboxRetrievalService.countItems(PLAYER));
    }
}
