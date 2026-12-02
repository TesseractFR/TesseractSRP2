package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import onl.tesseract.srp.market.domain.model.auction.ListingId;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuctionListingPurgeServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-26T12:00:00Z");
    private static final PlayerId SELLER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final CustomItemLot TITANIUM_LOT = new CustomItemLot(new MaterialName("TITANE"), Quality.GOOD, new ItemQuantity(16));
    private static final ListingId LISTING_ID = new ListingId(7);
    private static final ContractScroll SCROLL = new ContractScroll(new ContractId(42));

    private AuctionListingRepository auctionListingRepository;
    private RetrievalBoxRepository retrievalBoxRepository;
    private ContractScrollPort contractScrollPort;
    private AuctionListingPurgeService auctionListingPurgeService;

    @BeforeEach
    void setUp() {
        auctionListingRepository = mock(AuctionListingRepository.class);
        retrievalBoxRepository = mock(RetrievalBoxRepository.class);
        contractScrollPort = mock(ContractScrollPort.class);
        auctionListingPurgeService = new AuctionListingPurgeService(auctionListingRepository, retrievalBoxRepository, new ContractScrollValidityService(contractScrollPort),
                Clock.fixed(NOW, ZoneOffset.UTC));
        when(contractScrollPort.isValid(new ContractId(42))).thenReturn(true);
    }

    private static AuctionListing listing(AuctionItem item, Instant expiresAt) {
        return new AuctionListing(LISTING_ID, SELLER, item, MoneyValue.of(100), expiresAt);
    }

    @Test
    void purgeEndedListings_returnsExpiredItemsToTheirSeller() {
        // given
        when(auctionListingRepository.findAll()).thenReturn(List.of(listing(TITANIUM_LOT, NOW)));

        // when
        auctionListingPurgeService.purgeEndedListings();

        // then
        verify(auctionListingRepository).delete(LISTING_ID);
        verify(retrievalBoxRepository).add(SELLER, TITANIUM_LOT);
    }

    @Test
    void purgeEndedListings_returnsAValidScrollWhoseListingHasExpired() {
        // given
        when(auctionListingRepository.findAll()).thenReturn(List.of(listing(SCROLL, NOW)));

        // when
        auctionListingPurgeService.purgeEndedListings();

        // then
        verify(auctionListingRepository).delete(LISTING_ID);
        verify(retrievalBoxRepository).add(SELLER, SCROLL);
    }

    @Test
    void purgeEndedListings_deletesAScrollWhoseContractIsNoLongerValid() {
        // given
        when(auctionListingRepository.findAll()).thenReturn(List.of(listing(SCROLL, NOW.plusSeconds(60))));
        when(contractScrollPort.isValid(new ContractId(42))).thenReturn(false);

        // when
        auctionListingPurgeService.purgeEndedListings();

        // then
        verify(auctionListingRepository).delete(LISTING_ID);
        verify(retrievalBoxRepository, never()).add(any(), any());
    }

    @Test
    void purgeEndedListings_keepsOngoingListings() {
        // given
        when(auctionListingRepository.findAll()).thenReturn(List.of(listing(TITANIUM_LOT, NOW.plusSeconds(60)), listing(SCROLL, NOW.plusSeconds(60))));

        // when
        auctionListingPurgeService.purgeEndedListings();

        // then
        verify(auctionListingRepository, never()).delete(any());
    }
}
