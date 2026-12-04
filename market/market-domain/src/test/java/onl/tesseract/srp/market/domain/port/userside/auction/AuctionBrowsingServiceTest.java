package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import onl.tesseract.srp.market.domain.model.auction.ListingId;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionListingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuctionBrowsingServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-26T12:00:00Z");
    private static final PlayerId SELLER = new PlayerId(UUID.randomUUID());
    private static final MaterialName TITANIUM = new MaterialName("TITANE");

    private AuctionListingRepository auctionListingRepository;
    private AuctionBrowsingService auctionBrowsingService;

    @BeforeEach
    void setUp() {
        auctionListingRepository = mock(AuctionListingRepository.class);
        auctionBrowsingService = new AuctionBrowsingService(auctionListingRepository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private static AuctionListing listing(long id, AuctionItem item, int price, Instant expiresAt) {
        return new AuctionListing(new ListingId(id), SELLER, item, MoneyValue.of(price), expiresAt);
    }

    @Test
    void findOngoingListings_leavesOutTheExpiredListings() {
        // given
        Instant later = NOW.plusSeconds(60);
        AuctionListing expensiveGood = listing(1, new CustomItemLot(TITANIUM, Quality.GOOD, new ItemQuantity(16)), 300, later);
        AuctionListing cheapGood = listing(2, new CustomItemLot(TITANIUM, Quality.GOOD, new ItemQuantity(16)), 100, later);
        AuctionListing poor = listing(3, new CustomItemLot(TITANIUM, Quality.POOR, new ItemQuantity(16)), 50, later);
        AuctionListing expired = listing(4, new CustomItemLot(TITANIUM, Quality.GOOD, new ItemQuantity(16)), 10, NOW);
        AuctionListing scroll = listing(5, new ContractScroll(new ContractId(42)), 5, later);
        when(auctionListingRepository.findAll()).thenReturn(List.of(expensiveGood, cheapGood, poor, expired, scroll));

        // when
        List<AuctionListing> listings = auctionBrowsingService.findOngoingListings();

        // then : sans l'annonce expirée
        assertEquals(List.of(expensiveGood, cheapGood, poor, scroll), listings);
    }
}
