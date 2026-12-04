package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import onl.tesseract.srp.market.domain.model.auction.RetrievalItem;
import onl.tesseract.srp.market.domain.model.auction.RetrievalItemId;
import onl.tesseract.srp.market.domain.model.exception.InvalidContractScrollException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughRetrievalSpaceException;
import onl.tesseract.srp.market.domain.model.exception.RetrievalItemNotFoundException;
import onl.tesseract.srp.market.domain.model.exception.RetrievalItemNotOwnedException;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionInventoryPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.ContractScrollPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.RetrievalBoxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RetrievalBoxServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId OTHER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final RetrievalItem TITANIUM = new RetrievalItem(new RetrievalItemId(1), PLAYER,
            new CustomItemLot(new MaterialName("TITANE"), Quality.GOOD, new ItemQuantity(16)));
    private static final RetrievalItem SCROLL = new RetrievalItem(new RetrievalItemId(2), PLAYER, new ContractScroll(new ContractId(42)));

    private static final RetrievalItem EXPIRED_SCROLL = new RetrievalItem(new RetrievalItemId(4), PLAYER, new ContractScroll(new ContractId(43)));

    private RetrievalBoxRepository retrievalBoxRepository;
    private AuctionInventoryPort auctionInventoryPort;
    private RetrievalBoxService retrievalBoxService;

    @BeforeEach
    void setUp() {
        retrievalBoxRepository = mock(RetrievalBoxRepository.class);
        auctionInventoryPort = mock(AuctionInventoryPort.class);
        ContractScrollPort contractScrollPort = mock(ContractScrollPort.class);
        retrievalBoxService = new RetrievalBoxService(retrievalBoxRepository, auctionInventoryPort, new ContractScrollValidityService(contractScrollPort));
        when(retrievalBoxRepository.getById(TITANIUM.id())).thenReturn(TITANIUM);
        when(retrievalBoxRepository.getById(EXPIRED_SCROLL.id())).thenReturn(EXPIRED_SCROLL);
        when(contractScrollPort.isValid(new ContractId(42))).thenReturn(true);
        when(contractScrollPort.isValid(new ContractId(43))).thenReturn(false);
    }

    @Test
    void retrieve_throwsAndRemovesAScrollWhoseContractHasExpired() {
        // given : même avec de la place, un parchemin expiré ne se recrée pas
        when(auctionInventoryPort.hasSpaceFor(any(), any())).thenReturn(true);
        RetrievalItemId expiredScrollId = EXPIRED_SCROLL.id();

        // when / then
        assertThrows(InvalidContractScrollException.class, () -> retrievalBoxService.retrieve(PLAYER, expiredScrollId));
        verify(retrievalBoxRepository).delete(expiredScrollId);
        verify(auctionInventoryPort, never()).give(any(), any());
    }

    @Test
    void retrieveAll_removesTheExpiredScrollsWithoutGivingThem() {
        // given
        when(retrievalBoxRepository.findItemsByOwner(PLAYER)).thenReturn(List.of(EXPIRED_SCROLL, SCROLL));
        when(auctionInventoryPort.hasSpaceFor(any(), any())).thenReturn(true);

        // when
        int retrievedCount = retrievalBoxService.retrieveAll(PLAYER);

        // then
        assertEquals(1, retrievedCount);
        verify(retrievalBoxRepository).delete(EXPIRED_SCROLL.id());
        verify(auctionInventoryPort, never()).give(PLAYER, EXPIRED_SCROLL.item());
        verify(auctionInventoryPort).give(PLAYER, SCROLL.item());
    }

    @Test
    void retrieve_givesTheItemBackAndEmptiesItsPlace() {
        // given
        when(auctionInventoryPort.hasSpaceFor(PLAYER, TITANIUM.item())).thenReturn(true);

        // when
        retrievalBoxService.retrieve(PLAYER, TITANIUM.id());

        // then
        verify(retrievalBoxRepository).delete(TITANIUM.id());
        verify(auctionInventoryPort).give(PLAYER, TITANIUM.item());
    }

    @Test
    void retrieve_throwsAndKeepsTheItemWhenTheInventoryIsFull() {
        // given
        RetrievalItemId titaniumId = TITANIUM.id();

        // when / then
        assertThrows(NotEnoughRetrievalSpaceException.class, () -> retrievalBoxService.retrieve(PLAYER, titaniumId));
        verify(retrievalBoxRepository, never()).delete(any());
    }

    @Test
    void retrieve_throwsForTheItemOfAnotherPlayer() {
        // given
        RetrievalItemId titaniumId = TITANIUM.id();

        // when / then
        assertThrows(RetrievalItemNotOwnedException.class, () -> retrievalBoxService.retrieve(OTHER, titaniumId));
        verify(retrievalBoxRepository, never()).delete(any());
    }

    @Test
    void retrieve_throwsForAnItemNoLongerInTheBox() {
        // given
        RetrievalItemId retrievedItem = new RetrievalItemId(3);
        when(retrievalBoxRepository.getById(retrievedItem)).thenThrow(new RetrievalItemNotFoundException(retrievedItem));

        // when / then
        assertThrows(RetrievalItemNotFoundException.class, () -> retrievalBoxService.retrieve(PLAYER, retrievedItem));
    }

    @Test
    void retrieveAll_givesBackOnlyTheItemsThatFit() {
        // given
        when(retrievalBoxRepository.findItemsByOwner(PLAYER)).thenReturn(List.of(TITANIUM, SCROLL));
        when(auctionInventoryPort.hasSpaceFor(PLAYER, SCROLL.item())).thenReturn(true);

        // when
        int retrievedCount = retrievalBoxService.retrieveAll(PLAYER);

        // then
        assertEquals(1, retrievedCount);
        verify(retrievalBoxRepository).delete(SCROLL.id());
        verify(auctionInventoryPort).give(PLAYER, SCROLL.item());
        verify(retrievalBoxRepository, never()).delete(TITANIUM.id());
        verify(auctionInventoryPort, never()).give(PLAYER, TITANIUM.item());
    }

    @Test
    void findItemsByOwner_returnsTheItemsOfThePlayer() {
        // given
        when(retrievalBoxRepository.findItemsByOwner(PLAYER)).thenReturn(List.of(TITANIUM, SCROLL));

        // when / then
        assertEquals(List.of(TITANIUM, SCROLL), retrievalBoxService.findItemsByOwner(PLAYER));
    }
}
