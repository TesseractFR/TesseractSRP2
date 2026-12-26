package onl.tesseract.srp.market.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.adapter.serverside.jpa.entity.AuctionListingEntity;
import onl.tesseract.srp.market.adapter.serverside.jpa.repository.AuctionListingJpaRepository;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.AuctionListingDraft;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import onl.tesseract.srp.market.domain.model.auction.ListingId;
import onl.tesseract.srp.market.domain.model.exception.ListingNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuctionListingRepositoryJpaAdapterTest {

    private static final PlayerId SELLER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final Instant EXPIRES_AT = Instant.parse("2026-12-26T10:00:00Z");
    private static final AuctionListing LOT_LISTING = createListing(1,
            new CustomItemLot(new MaterialName("TITANE"), Quality.GOOD, new ItemQuantity(16)));
    private static final AuctionListing SCROLL_LISTING = createListing(2, new ContractScroll(new ContractId(42)));

    private final AuctionListingMapper auctionListingMapper = new AuctionListingMapper(new AuctionItemMapper());
    private AuctionListingJpaRepository auctionListingJpaRepository;
    private AuctionListingRepositoryJpaAdapter auctionListingRepositoryJpaAdapter;

    @BeforeEach
    void setUp() {
        auctionListingJpaRepository = mock(AuctionListingJpaRepository.class);
        auctionListingRepositoryJpaAdapter = new AuctionListingRepositoryJpaAdapter(auctionListingJpaRepository, auctionListingMapper);
        when(auctionListingJpaRepository.findBySellerUuid(SELLER.value())).thenReturn(List.of(auctionListingMapper.toEntity(LOT_LISTING)));
        when(auctionListingJpaRepository.save(any())).thenAnswer(invocation -> {
            AuctionListingEntity entity = invocation.getArgument(0);
            entity.setId(SCROLL_LISTING.id().value());
            return entity;
        });
    }

    private static AuctionListing createListing(long id, AuctionItem item) {
        return new AuctionListing(new ListingId(id), SELLER, item, MoneyValue.of(200), EXPIRES_AT);
    }

    @Test
    void create_returnsTheListingWithTheIdentifierOfTheDatabase() {
        // when
        AuctionListing listing = auctionListingRepositoryJpaAdapter.create(
                new AuctionListingDraft(SELLER, SCROLL_LISTING.item(), SCROLL_LISTING.price(), EXPIRES_AT));

        // then
        assertEquals(SCROLL_LISTING, listing);
    }

    @Test
    void findListingsBySeller_followsCreationsAndDeletionsWithoutReadingTheDatabaseAgain() {
        // given
        assertEquals(List.of(LOT_LISTING), auctionListingRepositoryJpaAdapter.findListingsBySeller(SELLER));

        // when
        auctionListingRepositoryJpaAdapter.create(new AuctionListingDraft(SELLER, SCROLL_LISTING.item(), SCROLL_LISTING.price(), EXPIRES_AT));

        // then
        assertEquals(List.of(LOT_LISTING, SCROLL_LISTING), auctionListingRepositoryJpaAdapter.findListingsBySeller(SELLER));
        auctionListingRepositoryJpaAdapter.deleteById(LOT_LISTING.id());
        assertEquals(1, auctionListingRepositoryJpaAdapter.countBySeller(SELLER));
        verify(auctionListingJpaRepository, times(1)).findBySellerUuid(SELLER.value());
    }

    @Test
    void getById_throwsWhenTheListingDoesNotExist() {
        // given
        ListingId unknownId = new ListingId(99);

        // when / then
        assertThrows(ListingNotFoundException.class, () -> auctionListingRepositoryJpaAdapter.getById(unknownId));
    }
}
