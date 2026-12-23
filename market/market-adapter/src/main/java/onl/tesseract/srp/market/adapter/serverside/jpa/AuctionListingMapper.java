package onl.tesseract.srp.market.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.serverside.jpa.entity.AuctionListingEntity;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.AuctionListingDraft;
import onl.tesseract.srp.market.domain.model.auction.ListingId;
import org.springframework.stereotype.Component;

/** Convertit les annonces du domaine en entités JPA et inversement. */
@Component
public class AuctionListingMapper {

    private final AuctionItemMapper auctionItemMapper;

    public AuctionListingMapper(AuctionItemMapper auctionItemMapper) {
        this.auctionItemMapper = auctionItemMapper;
    }

    /** @return l'entité d'une annonce neuve, sans identifiant, que la base complète à l'insertion */
    public AuctionListingEntity toEntity(AuctionListingDraft draft) {
        AuctionListingEntity entity = new AuctionListingEntity();
        entity.setSellerUuid(draft.seller().value());
        entity.setItem(auctionItemMapper.toEmbeddable(draft.item()));
        entity.setPrice(draft.price().value().intValueExact());
        entity.setExpiresAt(draft.expiresAt());
        return entity;
    }

    public AuctionListingEntity toEntity(AuctionListing listing) {
        AuctionListingEntity entity = toEntity(new AuctionListingDraft(listing.seller(), listing.item(), listing.price(), listing.expiresAt()));
        entity.setId(listing.id().value());
        return entity;
    }

    public AuctionListing toDomain(AuctionListingEntity entity) {
        return new AuctionListing(new ListingId(entity.getId()), new PlayerId(entity.getSellerUuid()),
                auctionItemMapper.toDomain(entity.getItem()), MoneyValue.of(entity.getPrice()), entity.getExpiresAt());
    }
}
