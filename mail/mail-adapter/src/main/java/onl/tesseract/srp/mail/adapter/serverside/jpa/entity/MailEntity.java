package onl.tesseract.srp.mail.adapter.serverside.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailStatus;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

/** Lettre persistée dans la table {@code t_mails}. Son identifiant est attribué par le domaine. */
@Entity
@Data
@NoArgsConstructor
@Table(name = "t_mails", indexes = @Index(name = "idx_mails_recipient", columnList = "recipient_uuid"))
public class MailEntity {
    @Id
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 36)
    private UUID id;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "recipient_uuid", nullable = false, length = 36)
    private UUID recipientUuid;

    /** Accepte {@code null} pour le futur courrier système : {@code hbm2ddl} ne retire pas un NOT NULL déjà posé. */
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "sender_player_uuid", length = 36)
    private UUID senderPlayerUuid;

    @Column(nullable = false, length = MailSubject.MAX_LENGTH)
    private String subject;

    @Column(nullable = false, length = MailBody.MAX_LENGTH)
    private String body;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private MailStatus status;
}
