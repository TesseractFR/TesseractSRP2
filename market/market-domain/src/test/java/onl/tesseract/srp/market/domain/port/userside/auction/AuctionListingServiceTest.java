package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.PlayerGrade;
import onl.tesseract.srp.market.domain.model.auction.AuctionDeposit;
import onl.tesseract.srp.market.domain.model.auction.AuctionListingDraft;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import onl.tesseract.srp.market.domain.model.auction.ListingLimit;
import onl.tesseract.srp.market.domain.model.auction.ListingQuota;
import onl.tesseract.srp.market.domain.model.exception.InvalidContractScrollException;
import onl.tesseract.srp.market.domain.model.exception.InvalidListingPriceException;
import onl.tesseract.srp.market.domain.model.exception.ListingLimitReachedException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughItemsToListException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughPlayerMoneyException;
import onl.tesseract.srp.market.domain.model.exception.NotSellableAtAuctionException;
import onl.tesseract.srp.market.domain.model.exception.ScrollPriceAboveCapException;
import onl.tesseract.srp.market.domain.port.serverside.CustomItemPort;
import onl.tesseract.srp.market.domain.port.serverside.PlayerMoneyPort;
import onl.tesseract.srp.market.domain.port.serverside.PlayerRankPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionConfigRepository;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionInventoryPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionListingRepository;
import onl.tesseract.srp.market.domain.port.serverside.auction.ContractScrollPort;
import onl.tesseract.srp.market.domain.port.serverside.auction.ListingLimitConfigPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuctionListingServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-26T12:00:00Z");
    private static final PlayerId SELLER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerGrade SELLER_GRADE = new PlayerGrade("Explorateur");
    private static final MaterialName TITANIUM = new MaterialName("TITANE");
    private static final CustomItemLot TITANIUM_LOT = new CustomItemLot(TITANIUM, Quality.GOOD, new ItemQuantity(16));
    private static final ContractScroll SCROLL = new ContractScroll(new ContractId(42));

    private AuctionListingRepository auctionListingRepository;
    private AuctionInventoryPort auctionInventoryPort;
    private PlayerMoneyPort playerMoneyPort;
    private CustomItemPort customItemPort;
    private ContractScrollPort contractScrollPort;
    private ListingLimitConfigPort listingLimitConfigPort;
    private AuctionListingService auctionListingService;

    @BeforeEach
    void setUp() {
        auctionListingRepository = mock(AuctionListingRepository.class);
        auctionInventoryPort = mock(AuctionInventoryPort.class);
        playerMoneyPort = mock(PlayerMoneyPort.class);
        customItemPort = mock(CustomItemPort.class);
        contractScrollPort = mock(ContractScrollPort.class);
        PlayerRankPort playerRankPort = mock(PlayerRankPort.class);
        listingLimitConfigPort = mock(ListingLimitConfigPort.class);
        AuctionConfigRepository auctionConfigRepository = mock(AuctionConfigRepository.class);
        auctionListingService = new AuctionListingService(auctionListingRepository, auctionInventoryPort, playerMoneyPort,
                customItemPort, contractScrollPort, playerRankPort, listingLimitConfigPort, auctionConfigRepository, Clock.fixed(NOW, ZoneOffset.UTC));

        when(customItemPort.isCustomMaterial(TITANIUM)).thenReturn(true);
        when(contractScrollPort.findReward(new ContractId(42))).thenReturn(Optional.of(MoneyValue.of(1000)));
        when(playerRankPort.getPlayerGrade(SELLER)).thenReturn(SELLER_GRADE);
        when(listingLimitConfigPort.findListingLimit(SELLER_GRADE)).thenReturn(Optional.of(new ListingLimit(3)));
        when(auctionConfigRepository.getListingDuration()).thenReturn(Duration.ofDays(3));
        when(auctionConfigRepository.getScrollMaxPricePercent()).thenReturn(70);
        when(auctionConfigRepository.getDeposit()).thenReturn(new AuctionDeposit(MoneyValue.of(10)));
        when(auctionInventoryPort.hasItem(any(), any())).thenReturn(true);
        when(auctionInventoryPort.getMaxStackSize(TITANIUM)).thenReturn(64);
    }

    @Test
    void findSellableLotsBySeller_returnsTheCustomItemLotsOfTheSeller() {
        // given
        when(auctionInventoryPort.findCustomItemLotsByPlayer(SELLER)).thenReturn(List.of(TITANIUM_LOT));

        // when / then
        assertEquals(List.of(TITANIUM_LOT), auctionListingService.findSellableLotsBySeller(SELLER));
    }

    @Test
    void createListing_takesTheItemFromTheSellerAndCreatesTheListingForTheConfiguredDuration() {
        // when
        auctionListingService.createListing(SELLER, TITANIUM_LOT, MoneyValue.of(100));

        // then
        verify(auctionInventoryPort).remove(SELLER, TITANIUM_LOT);
        verify(auctionListingRepository).create(new AuctionListingDraft(SELLER, TITANIUM_LOT, MoneyValue.of(100), NOW.plus(Duration.ofDays(3))));
    }

    @Test
    void createListing_makesTheSellerPayTheDeposit() {
        // when
        auctionListingService.createListing(SELLER, TITANIUM_LOT, MoneyValue.of(100));

        // then
        verify(playerMoneyPort).withdraw(SELLER, MoneyValue.of(10));
    }

    @Test
    void createListing_throwsAndKeepsTheItemsWhenTheSellerCannotPayTheDeposit() {
        // given
        doThrow(new NotEnoughPlayerMoneyException(SELLER, MoneyValue.of(10))).when(playerMoneyPort).withdraw(SELLER, MoneyValue.of(10));
        MoneyValue amount = MoneyValue.of(100);

        // when / then
        assertThrows(NotEnoughPlayerMoneyException.class, () -> auctionListingService.createListing(SELLER, TITANIUM_LOT, amount));
        verify(auctionInventoryPort, never()).remove(any(), any());
        verify(auctionListingRepository, never()).create(any());
    }

    @Test
    void getDeposit_paysForEachStackOfTheLot() {
        // given : 100 items font un stack plein et un stack incomplet
        CustomItemLot lot = new CustomItemLot(TITANIUM, Quality.GOOD, new ItemQuantity(100));

        // when / then
        assertEquals(MoneyValue.of(20), auctionListingService.getDeposit(lot));
    }

    @Test
    void getDeposit_countsAScrollAsOneStack() {
        // when / then
        assertEquals(MoneyValue.of(10), auctionListingService.getDeposit(SCROLL));
    }

    @Test
    void createListing_throwsForAVanillaItem() {
        // given
        CustomItemLot stone = new CustomItemLot(new MaterialName("STONE"), Quality.POOR, new ItemQuantity(64));
        MoneyValue amount = MoneyValue.of(100);

        // when / then
        assertThrows(NotSellableAtAuctionException.class, () -> auctionListingService.createListing(SELLER, stone, amount));
        verify(auctionInventoryPort, never()).remove(any(), any());
    }

    @Test
    void createListing_throwsAndKeepsTheItemsForAFreeListing() {
        // given
        MoneyValue amount = MoneyValue.of(0);

        // when / then
        assertThrows(InvalidListingPriceException.class, () -> auctionListingService.createListing(SELLER, TITANIUM_LOT, amount));
        verify(auctionInventoryPort, never()).remove(any(), any());
    }

    @Test
    void createListing_throwsWhenTheSellerDoesNotHaveTheItems() {
        // given
        when(auctionInventoryPort.hasItem(SELLER, TITANIUM_LOT)).thenReturn(false);
        MoneyValue amount = MoneyValue.of(100);

        // when / then
        assertThrows(NotEnoughItemsToListException.class, () -> auctionListingService.createListing(SELLER, TITANIUM_LOT, amount));
        verify(auctionInventoryPort, never()).remove(any(), any());
        verify(auctionListingRepository, never()).create(any());
    }

    @Test
    void createListing_throwsWhenTheSellerHasReachedTheLimitOfItsGrade() {
        // given
        when(auctionListingRepository.countBySeller(SELLER)).thenReturn(3);
        MoneyValue amount = MoneyValue.of(100);

        // when / then
        assertThrows(ListingLimitReachedException.class, () -> auctionListingService.createListing(SELLER, TITANIUM_LOT, amount));
        verify(auctionInventoryPort, never()).remove(any(), any());
    }

    @Test
    void getQuota_returnsTheActiveListingsAndTheLimitOfTheGrade() {
        // given
        when(auctionListingRepository.countBySeller(SELLER)).thenReturn(2);

        // when / then
        assertEquals(new ListingQuota(2, 3), auctionListingService.getQuota(SELLER));
    }

    @Test
    void getQuota_allowsNoListingWhenTheGradeIsNotConfigured() {
        // given
        when(listingLimitConfigPort.findListingLimit(SELLER_GRADE)).thenReturn(Optional.empty());

        // when / then
        assertEquals(new ListingQuota(0, 0), auctionListingService.getQuota(SELLER));
    }

    @Test
    void createListing_throwsWhenTheGradeIsNotConfigured() {
        // given
        when(listingLimitConfigPort.findListingLimit(SELLER_GRADE)).thenReturn(Optional.empty());
        MoneyValue amount = MoneyValue.of(100);

        // when / then
        assertThrows(ListingLimitReachedException.class, () -> auctionListingService.createListing(SELLER, TITANIUM_LOT, amount));
        verify(auctionInventoryPort, never()).remove(any(), any());
    }

    @Test
    void createListing_acceptsAScrollAtItsCap() {
        // when : 70 % de 1 000 lys
        auctionListingService.createListing(SELLER, SCROLL, MoneyValue.of(700));

        // then
        verify(auctionInventoryPort).remove(SELLER, SCROLL);
        verify(auctionListingRepository).create(new AuctionListingDraft(SELLER, SCROLL, MoneyValue.of(700), NOW.plus(Duration.ofDays(3))));
    }

    @Test
    void createListing_throwsForAScrollWhenTheSellerHasReachedTheLimitOfItsGrade() {
        // given
        when(auctionListingRepository.countBySeller(SELLER)).thenReturn(3);
        MoneyValue price = MoneyValue.of(700);

        // when / then
        assertThrows(ListingLimitReachedException.class, () -> auctionListingService.createListing(SELLER, SCROLL, price));
        verify(auctionInventoryPort, never()).remove(any(), any());
    }

    @Test
    void createListing_throwsForAScrollAboveItsCap() {
        // given
        MoneyValue amount = MoneyValue.of(701);

        // when / then
        ScrollPriceAboveCapException exception = assertThrows(ScrollPriceAboveCapException.class, () -> auctionListingService.createListing(SELLER, SCROLL, amount));
        assertEquals(MoneyValue.of(700), exception.getMaxPrice());
    }

    @Test
    void createListing_throwsAndKeepsTheScrollWhenItsContractHasExpired() {
        // given
        when(contractScrollPort.findReward(new ContractId(42))).thenReturn(Optional.empty());
        MoneyValue amount = MoneyValue.of(100);

        // when / then
        assertThrows(InvalidContractScrollException.class, () -> auctionListingService.createListing(SELLER, SCROLL, amount));
        verify(auctionInventoryPort, never()).remove(any(), any());
    }

    @Test
    void getScrollMaxPrice_isTheConfiguredShareOfTheReward() {
        // when / then : 70 % de 1 000 lys
        assertEquals(MoneyValue.of(700), auctionListingService.getScrollMaxPrice(SCROLL));
    }

    @Test
    void findSellableScrollsBySeller_returnsTheScrollsOfTheSeller() {
        // given
        when(auctionInventoryPort.findContractScrollsByPlayer(SELLER)).thenReturn(List.of(SCROLL));

        // when / then
        assertEquals(List.of(SCROLL), auctionListingService.findSellableScrollsBySeller(SELLER));
    }
}
