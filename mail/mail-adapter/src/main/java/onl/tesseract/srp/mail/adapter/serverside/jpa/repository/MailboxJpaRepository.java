package onl.tesseract.srp.mail.adapter.serverside.jpa.repository;

import onl.tesseract.srp.mail.adapter.serverside.jpa.entity.MailboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MailboxJpaRepository extends JpaRepository<MailboxEntity, UUID> {
    Optional<MailboxEntity> findByWorldAndXAndYAndZ(String world, int x, int y, int z);
}
