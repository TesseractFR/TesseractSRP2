package onl.tesseract.srp.mail.adapter.serverside.jpa.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailStatus;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSource;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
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

    /** Joueur qui a écrit la lettre, {@code null} pour un courrier système. */
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "sender_player_uuid", length = 36)
    private UUID senderPlayerUuid;

    /**
     * Origine d'un courrier système, {@code null} pour la lettre d'un joueur. Stockée en texte et non en ENUM MySQL :
     * {@code hbm2ddl} n'ajouterait pas les futures origines à la colonne.
     */
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "system_source", length = 32)
    private SystemMailSource systemSource;

    @Column(nullable = false, length = MailSubject.MAX_LENGTH)
    private String subject;

    @Column(nullable = false, length = MailBody.MAX_LENGTH)
    private String body;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private MailStatus status;

    /** Lus en une seule requête pour toute la liste du courrier, au lieu d'une par lettre. */
    @ElementCollection(fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "t_mail_attachments", joinColumns = @JoinColumn(name = "mail_id"))
    @OrderColumn(name = "attachment_index")
    private List<MailAttachmentEntity> attachments = new ArrayList<>();
}
