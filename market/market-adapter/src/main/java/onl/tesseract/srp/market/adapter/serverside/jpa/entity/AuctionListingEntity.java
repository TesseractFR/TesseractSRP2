package onl.tesseract.srp.market.adapter.serverside.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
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

import java.time.Instant;
import java.util.UUID;

/** Annonce de l'hôtel des ventes persistée dans la table {@code t_market_listings}. */
@Entity
@Data
@NoArgsConstructor
@Table(name = "t_market_listings", indexes = @Index(name = "idx_market_listings_seller", columnList = "seller_uuid"))
public class AuctionListingEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "seller_uuid", nullable = false, length = 36)
    private UUID sellerUuid;

    @Embedded
    private AuctionItemEmbeddable item;

    @Column(nullable = false)
    private int price;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
}
