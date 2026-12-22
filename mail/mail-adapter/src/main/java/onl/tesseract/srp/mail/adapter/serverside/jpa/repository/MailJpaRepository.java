package onl.tesseract.srp.mail.adapter.serverside.jpa.repository;

import onl.tesseract.srp.mail.adapter.serverside.jpa.entity.MailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MailJpaRepository extends JpaRepository<MailEntity, UUID> {
    List<MailEntity> findByRecipientUuidOrderBySentAtDesc(UUID recipientUuid);
}
