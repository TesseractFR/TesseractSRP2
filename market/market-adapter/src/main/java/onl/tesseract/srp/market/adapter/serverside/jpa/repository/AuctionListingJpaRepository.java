package onl.tesseract.srp.market.adapter.serverside.jpa.repository;

import onl.tesseract.srp.market.adapter.serverside.jpa.entity.AuctionListingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AuctionListingJpaRepository extends JpaRepository<AuctionListingEntity, Long> {
    List<AuctionListingEntity> findBySellerUuid(UUID sellerUuid);
}
