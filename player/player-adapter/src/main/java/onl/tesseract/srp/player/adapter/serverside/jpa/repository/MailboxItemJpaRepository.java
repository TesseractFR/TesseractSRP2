package onl.tesseract.srp.player.adapter.serverside.jpa.repository;

import onl.tesseract.srp.player.adapter.serverside.jpa.entity.MailboxItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MailboxItemJpaRepository extends JpaRepository<MailboxItemEntity, Long> {
    List<MailboxItemEntity> findByPlayerUuidOrderById(UUID playerUuid);
}
