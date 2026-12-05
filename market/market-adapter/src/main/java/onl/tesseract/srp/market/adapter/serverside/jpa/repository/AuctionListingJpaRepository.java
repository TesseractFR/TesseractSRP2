package onl.tesseract.srp.market.adapter.serverside.jpa.repository;

import onl.tesseract.srp.market.adapter.serverside.jpa.entity.AuctionListingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuctionListingJpaRepository extends JpaRepository<AuctionListingEntity, Long> {
    List<AuctionListingEntity> findBySellerUuidOrderById(String sellerUuid);

    int countBySellerUuid(String sellerUuid);
}
