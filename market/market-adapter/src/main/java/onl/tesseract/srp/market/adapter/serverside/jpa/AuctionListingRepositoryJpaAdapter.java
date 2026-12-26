package onl.tesseract.srp.market.adapter.serverside.jpa;

import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.cache.MultiIndex;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.serverside.jpa.entity.AuctionListingEntity;
import onl.tesseract.srp.market.adapter.serverside.jpa.repository.AuctionListingJpaRepository;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.AuctionListingDraft;
import onl.tesseract.srp.market.domain.model.auction.ListingId;
import onl.tesseract.srp.market.domain.model.exception.ListingNotFoundException;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionListingRepository;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/** Persiste les annonces dans la table {@code t_market_listings}, avec un cache par identifiant et par vendeur. */
@Component
public class AuctionListingRepositoryJpaAdapter extends CachedRepositoryJpaAdapter<AuctionListing, ListingId, AuctionListingEntity, Long>
        implements AuctionListingRepository {

    private static final MultiIndex<PlayerId, AuctionListing> BY_SELLER = MultiIndex.of("bySeller",
            listing -> List.of(listing.seller()));

    private final AuctionListingJpaRepository auctionListingJpaRepository;
    private final AuctionListingMapper auctionListingMapper;

    public AuctionListingRepositoryJpaAdapter(AuctionListingJpaRepository auctionListingJpaRepository,
                                              AuctionListingMapper auctionListingMapper) {
        super(auctionListingJpaRepository, AggregateCache.<ListingId, AuctionListing>builder("auctionListing")
                .identifiedBy(AuctionListing::id)
                .maximumSize(5_000)
                .multiIndex(BY_SELLER)
                .build());
        this.auctionListingJpaRepository = auctionListingJpaRepository;
        this.auctionListingMapper = auctionListingMapper;
    }

    @Override
    public AuctionListing create(AuctionListingDraft draft) {
        AuctionListing listing = toDomain(auctionListingJpaRepository.save(auctionListingMapper.toEntity(draft)));
        getCache().put(listing);
        return listing;
    }

    @Override
    public List<AuctionListing> findAll() {
        return auctionListingJpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    /** Le cache ne garde pas l'ordre : la base attribue les identifiants dans l'ordre de création. */
    @Override
    public List<AuctionListing> findListingsBySeller(PlayerId seller) {
        return getCache().findAllByIndex(BY_SELLER, seller, player -> auctionListingJpaRepository.findBySellerUuid(player.value())
                        .stream()
                        .map(this::toDomain)
                        .toList())
                .stream()
                .sorted(Comparator.comparingLong(listing -> listing.id().value()))
                .toList();
    }

    @Override
    public int countBySeller(PlayerId seller) {
        return findListingsBySeller(seller).size();
    }

    @Override
    protected RuntimeException notFound(ListingId id) {
        return new ListingNotFoundException(id);
    }

    @Override
    protected Long toEntityId(ListingId id) {
        return id.value();
    }

    @Override
    protected AuctionListing toDomain(AuctionListingEntity entity) {
        return auctionListingMapper.toDomain(entity);
    }

    @Override
    protected AuctionListingEntity toEntity(AuctionListing listing) {
        return auctionListingMapper.toEntity(listing);
    }
}
