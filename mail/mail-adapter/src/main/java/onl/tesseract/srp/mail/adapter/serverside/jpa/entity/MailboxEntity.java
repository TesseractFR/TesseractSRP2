package onl.tesseract.srp.mail.adapter.serverside.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/** Boîte aux lettres persistée dans la table {@code t_mailboxes}. La clé est le propriétaire : il n'a qu'une boîte. */
@Entity
@Data
@NoArgsConstructor
@Table(name = "t_mailboxes", uniqueConstraints = @UniqueConstraint(name = "uk_mailboxes_location",
        columnNames = {"world", "x", "y", "z"}))
public class MailboxEntity {
    @Id
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "owner_uuid", length = 36)
    private UUID ownerUuid;

    @Column(nullable = false, length = 64)
    private String world;

    @Column(nullable = false)
    private int x;

    @Column(nullable = false)
    private int y;

    @Column(nullable = false)
    private int z;
}
