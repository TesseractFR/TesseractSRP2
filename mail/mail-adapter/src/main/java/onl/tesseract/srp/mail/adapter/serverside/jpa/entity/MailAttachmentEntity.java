package onl.tesseract.srp.mail.adapter.serverside.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.Length;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/** Objet joint à une lettre, persisté dans la table {@code t_mail_attachments} jusqu'à ce que le destinataire le récupère. */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MailAttachmentEntity {
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "attachment_id", nullable = false, length = 36)
    private UUID id;

    /** Pile d'items sérialisée par Paper. Un livre écrit dépasse la taille d'un BLOB ordinaire. */
    @Column(name = "item_data", nullable = false, length = Length.LONG32)
    private byte[] itemData;
}
