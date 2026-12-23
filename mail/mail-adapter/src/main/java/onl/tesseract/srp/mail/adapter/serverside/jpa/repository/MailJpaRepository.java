package onl.tesseract.srp.mail.adapter.serverside.jpa.repository;

import onl.tesseract.srp.mail.adapter.serverside.jpa.entity.MailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface MailJpaRepository extends JpaRepository<MailEntity, UUID> {
    List<MailEntity> findByRecipientUuid(UUID recipientUuid);

    /** Ne lit que les identifiants : les objets joints peuvent être volumineux. */
    @Query("select mail.id from MailEntity mail where mail.sentAt < :instant")
    List<UUID> findIdsSentBefore(@Param("instant") Instant instant);
}
