package onl.tesseract.srp.economy.adapter.serverside.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Transaction persistée dans la table {@code t_economy_transaction}. */
@Entity
@Data
@NoArgsConstructor
@Table(name = "t_economy_transaction", indexes = {
        @Index(name = "idx_economy_transaction_source", columnList = "source_id, occurred_at"),
        @Index(name = "idx_economy_transaction_destination", columnList = "destination_id, occurred_at")
})
public class TransactionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "source_id", nullable = false, length = 36)
    private UUID sourceId;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "destination_id", nullable = false, length = 36)
    private UUID destinationId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private String reason;

    @Column(name = "sub_reason", nullable = false)
    private String subReason;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String detail;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;
}
