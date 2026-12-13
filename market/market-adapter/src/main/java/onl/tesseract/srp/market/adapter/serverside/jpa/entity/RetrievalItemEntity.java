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

/** Objet d'une boîte de retrait persisté dans la table {@code t_market_retrieval_items}. */
@Entity
@Data
@NoArgsConstructor
@Table(name = "t_market_retrieval_items", indexes = @Index(name = "idx_market_retrieval_owner", columnList = "owner_uuid"))
public class RetrievalItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_uuid", nullable = false, length = 36)
    private String ownerUuid;

    @Embedded
    private AuctionItemEmbeddable item;
}
