package onl.tesseract.srp.market.adapter.serverside.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;
import lombok.NoArgsConstructor;
import onl.tesseract.srp.common.domain.model.enums.Quality;

/**
 * Objet de l'hôtel des ventes, enregistré avec l'annonce ou dans la boîte de retrait. Un lot d'items custom
 * renseigne le matériau, la qualité et la quantité ; un parchemin renseigne l'identifiant de son contrat.
 */
@Embeddable
@Data
@NoArgsConstructor
public class AuctionItemEmbeddable {
    @Enumerated(EnumType.STRING)
    @Column(name = "item_kind", nullable = false)
    private AuctionItemKind kind;

    @Column
    private String material;

    @Enumerated(EnumType.STRING)
    @Column
    private Quality quality;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "contract_id")
    private Long contractId;
}
