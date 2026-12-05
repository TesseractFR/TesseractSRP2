package onl.tesseract.srp.market.adapter.serverside.jpa.repository;

import onl.tesseract.srp.market.adapter.serverside.jpa.entity.RetrievalItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RetrievalItemJpaRepository extends JpaRepository<RetrievalItemEntity, Long> {
    List<RetrievalItemEntity> findByOwnerUuidOrderById(String ownerUuid);
}
