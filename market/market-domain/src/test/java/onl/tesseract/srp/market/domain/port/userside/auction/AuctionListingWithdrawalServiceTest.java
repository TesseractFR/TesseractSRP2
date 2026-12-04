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
import onl.tesseract.srp.market.domain.model.exception.ListingNotOwnedException;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionListingRepository;
import onl.tesseract.srp.market.domain.port.serverside.auction.RetrievalBoxRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuctionListingWithdrawalServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-26T12:00:00Z");
    private static final PlayerId SELLER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final CustomItemLot TITANIUM_LOT = new CustomItemLot(new MaterialName("TITANE"), Quality.GOOD, new ItemQuantity(16));
    private static final ListingId LISTING_ID = new ListingId(7);
    private static final PlayerId OTHER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000002"));

    private AuctionListingRepository auctionListingRepository;
    private RetrievalBoxRepository retrievalBoxRepository;
    private AuctionListingWithdrawalService auctionListingWithdrawalService;

    @BeforeEach
    void setUp() {
        auctionListingRepository = mock(AuctionListingRepository.class);
        retrievalBoxRepository = mock(RetrievalBoxRepository.class);
        auctionListingWithdrawalService = new AuctionListingWithdrawalService(auctionListingRepository, retrievalBoxRepository);
        when(auctionListingRepository.getById(LISTING_ID)).thenReturn(listing(TITANIUM_LOT, NOW.plusSeconds(60)));
    }

    private static AuctionListing listing(AuctionItem item, Instant expiresAt) {
        return new AuctionListing(LISTING_ID, SELLER, item, MoneyValue.of(100), expiresAt);
    }

    @Test
    void withdraw_movesTheItemToTheRetrievalBoxOfTheSeller() {
        // when
        auctionListingWithdrawalService.withdraw(SELLER, LISTING_ID);

        // then
        verify(auctionListingRepository).delete(LISTING_ID);
        verify(retrievalBoxRepository).add(SELLER, TITANIUM_LOT);
    }

    @Test
    void withdraw_throwsForAnotherPlayer() {
        // when / then
        assertThrows(ListingNotOwnedException.class, () -> auctionListingWithdrawalService.withdraw(OTHER, LISTING_ID));
        verify(auctionListingRepository, never()).delete(any());
    }
}
