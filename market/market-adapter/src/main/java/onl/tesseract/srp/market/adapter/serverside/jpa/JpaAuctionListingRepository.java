package onl.tesseract.srp.market.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.serverside.jpa.entity.AuctionListingEntity;
import onl.tesseract.srp.market.adapter.serverside.jpa.repository.AuctionListingJpaRepository;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.AuctionListingDraft;
import onl.tesseract.srp.market.domain.model.auction.ListingId;
import onl.tesseract.srp.market.domain.model.exception.ListingNotFoundException;
import onl.tesseract.srp.market.domain.port.serverside.auction.AuctionListingRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Persiste les annonces de l'hôtel des ventes dans la table {@code t_market_listings}. */
@Component
public class JpaAuctionListingRepository implements AuctionListingRepository {

    private final AuctionListingJpaRepository auctionListingJpaRepository;
    private final AuctionItemMapper auctionItemMapper;

    public JpaAuctionListingRepository(AuctionListingJpaRepository auctionListingJpaRepository, AuctionItemMapper auctionItemMapper) {
        this.auctionListingJpaRepository = auctionListingJpaRepository;
        this.auctionItemMapper = auctionItemMapper;
    }

    @Override
    @Transactional
    public AuctionListing create(AuctionListingDraft draft) {
        AuctionListingEntity entity = new AuctionListingEntity();
        entity.setSellerUuid(draft.seller().value().toString());
        entity.setItem(auctionItemMapper.toEmbeddable(draft.item()));
        entity.setPrice(draft.price().value().intValueExact());
        entity.setExpiresAt(draft.expiresAt());
        return toDomain(auctionListingJpaRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public AuctionListing getById(ListingId listingId) {
        return auctionListingJpaRepository.findById(listingId.value())
                .map(this::toDomain)
                .orElseThrow(() -> new ListingNotFoundException(listingId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuctionListing> findAll() {
        return auctionListingJpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuctionListing> findListingsBySeller(PlayerId seller) {
        return auctionListingJpaRepository.findBySellerUuidOrderById(seller.value().toString()).stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public int countBySeller(PlayerId seller) {
        return auctionListingJpaRepository.countBySellerUuid(seller.value().toString());
    }

    @Override
    @Transactional
    public void delete(ListingId listingId) {
        auctionListingJpaRepository.deleteById(listingId.value());
    }

    private AuctionListing toDomain(AuctionListingEntity entity) {
        return new AuctionListing(new ListingId(entity.getId()), new PlayerId(UUID.fromString(entity.getSellerUuid())),
                auctionItemMapper.toDomain(entity.getItem()), MoneyValue.of(entity.getPrice()), entity.getExpiresAt());
    }
}
