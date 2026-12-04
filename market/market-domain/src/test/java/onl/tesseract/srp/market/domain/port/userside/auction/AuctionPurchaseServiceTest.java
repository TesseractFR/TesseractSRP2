package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.AuctionPurchase;
import onl.tesseract.srp.market.domain.model.auction.AuctionTax;
import onl.tesseract.srp.market.domain.model.auction.AuctionTaxBracket;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import onl.tesseract.srp.market.domain.model.auction.ListingId;
import onl.tesseract.srp.market.domain.model.exception.InvalidContractScrollException;
import onl.tesseract.srp.market.domain.model.exception.ListingNotFoundException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughPlayerMoneyException;
import onl.tesseract.srp.market.domain.model.exception.OwnListingPurchaseException;
import onl.tesseract.srp.market.domain.port.serverside.PlayerMoneyPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionConfigRepository;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionInventoryPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionListingRepository;
import onl.tesseract.srp.market.domain.port.serverside.auction.ContractScrollPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.RetrievalBoxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuctionPurchaseServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-26T12:00:00Z");
    private static final PlayerId SELLER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId BUYER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final CustomItemLot TITANIUM_LOT = new CustomItemLot(new MaterialName("TITANE"), Quality.GOOD, new ItemQuantity(16));
    private static final ListingId LISTING_ID = new ListingId(7);

    private AuctionListingRepository auctionListingRepository;
    private RetrievalBoxRepository retrievalBoxRepository;
    private AuctionInventoryPort auctionInventoryPort;
    private PlayerMoneyPort playerMoneyPort;
    private ContractScrollPort contractScrollPort;
    private AuctionPurchaseService auctionPurchaseService;

    @BeforeEach
    void setUp() {
        auctionListingRepository = mock(AuctionListingRepository.class);
        retrievalBoxRepository = mock(RetrievalBoxRepository.class);
        auctionInventoryPort = mock(AuctionInventoryPort.class);
        playerMoneyPort = mock(PlayerMoneyPort.class);
        contractScrollPort = mock(ContractScrollPort.class);
        AuctionConfigRepository auctionConfigRepository = mock(AuctionConfigRepository.class);
        auctionPurchaseService = new AuctionPurchaseService(auctionListingRepository, retrievalBoxRepository, auctionInventoryPort,
                playerMoneyPort, new ContractScrollValidityService(contractScrollPort), auctionConfigRepository, Clock.fixed(NOW, ZoneOffset.UTC));

        when(auctionConfigRepository.getTax()).thenReturn(new AuctionTax(List.of(new AuctionTaxBracket(MoneyValue.of(0), 10))));
        when(auctionInventoryPort.hasSpaceFor(any(), any())).thenReturn(true);
    }

    private void givenListing(AuctionItem item, Instant expiresAt) {
        when(auctionListingRepository.getById(LISTING_ID))
                .thenReturn(new AuctionListing(LISTING_ID, SELLER, item, MoneyValue.of(200), expiresAt));
    }

    @Test
    void buy_paysTheSellerThePriceMinusTheTaxAndGivesTheItemToTheBuyer() {
        // given : 200 lys taxés à 10 %
        givenListing(TITANIUM_LOT, NOW.plusSeconds(60));

        // when
        AuctionPurchase purchase = auctionPurchaseService.buy(BUYER, LISTING_ID);

        // then
        verify(playerMoneyPort).withdraw(BUYER, MoneyValue.of(200));
        verify(auctionListingRepository).delete(LISTING_ID);
        verify(auctionInventoryPort).give(BUYER, TITANIUM_LOT);
        verify(playerMoneyPort).deposit(SELLER, MoneyValue.of(180));
        assertEquals(MoneyValue.of(20), purchase.sale().tax());
    }

    @Test
    void buy_sendsTheItemToTheRetrievalBoxWhenTheInventoryIsFull() {
        // given
        givenListing(TITANIUM_LOT, NOW.plusSeconds(60));
        when(auctionInventoryPort.hasSpaceFor(BUYER, TITANIUM_LOT)).thenReturn(false);

        // when
        AuctionPurchase purchase = auctionPurchaseService.buy(BUYER, LISTING_ID);

        // then
        verify(retrievalBoxRepository).add(BUYER, TITANIUM_LOT);
        verify(auctionInventoryPort, never()).give(any(), any());
        assertTrue(purchase.deliveredToRetrievalBox());
    }

    @Test
    void buy_throwsAndKeepsTheListingWhenTheBuyerCannotPay() {
        // given
        givenListing(TITANIUM_LOT, NOW.plusSeconds(60));
        doThrow(new NotEnoughPlayerMoneyException(BUYER, MoneyValue.of(200))).when(playerMoneyPort).withdraw(BUYER, MoneyValue.of(200));

        // when / then
        assertThrows(NotEnoughPlayerMoneyException.class, () -> auctionPurchaseService.buy(BUYER, LISTING_ID));
        verify(auctionListingRepository, never()).delete(any());
        verify(auctionInventoryPort, never()).give(any(), any());
    }

    @Test
    void buy_throwsForTheSeller() {
        // given
        givenListing(TITANIUM_LOT, NOW.plusSeconds(60));

        // when / then
        assertThrows(OwnListingPurchaseException.class, () -> auctionPurchaseService.buy(SELLER, LISTING_ID));
    }

    @Test
    void buy_throwsForAnExpiredListing() {
        // given
        givenListing(TITANIUM_LOT, NOW);

        // when / then
        assertThrows(ListingNotFoundException.class, () -> auctionPurchaseService.buy(BUYER, LISTING_ID));
    }

    @Test
    void buy_givesAValidScrollToTheBuyer() {
        // given
        ContractScroll scroll = new ContractScroll(new ContractId(42));
        givenListing(scroll, NOW.plusSeconds(60));
        when(contractScrollPort.isValid(new ContractId(42))).thenReturn(true);

        // when
        auctionPurchaseService.buy(BUYER, LISTING_ID);

        // then
        verify(playerMoneyPort).withdraw(BUYER, MoneyValue.of(200));
        verify(auctionListingRepository).delete(LISTING_ID);
        verify(auctionInventoryPort).give(BUYER, scroll);
    }

    @Test
    void buy_throwsAndDeletesTheListingOfAnInvalidScroll() {
        // given
        givenListing(new ContractScroll(new ContractId(42)), NOW.plusSeconds(60));

        // when / then
        assertThrows(InvalidContractScrollException.class, () -> auctionPurchaseService.buy(BUYER, LISTING_ID));
        verify(auctionListingRepository).delete(LISTING_ID);
        verify(playerMoneyPort, never()).withdraw(any(), any());
    }
}
