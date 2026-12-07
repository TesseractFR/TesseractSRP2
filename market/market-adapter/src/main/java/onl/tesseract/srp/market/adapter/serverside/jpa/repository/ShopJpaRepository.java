package onl.tesseract.srp.market.adapter.serverside.jpa.repository;

import onl.tesseract.srp.market.adapter.serverside.jpa.entity.ShopEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShopJpaRepository extends JpaRepository<ShopEntity, Long> {
    Optional<ShopEntity> findByWorldAndXAndYAndZ(String world, int x, int y, int z);

    int countByOwnerPlayerUuid(UUID ownerPlayerUuid);

    int countByOwnerGuildUuid(UUID ownerGuildUuid);
}
