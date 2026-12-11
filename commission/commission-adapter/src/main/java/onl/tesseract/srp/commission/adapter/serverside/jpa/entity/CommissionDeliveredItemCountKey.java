package onl.tesseract.srp.commission.adapter.serverside.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import onl.tesseract.srp.commission.domain.model.commission.CommissionType;
import onl.tesseract.srp.common.domain.model.enums.Quality;

/** Clé d'un compteur d'items livrés : le tableau, le type de commission et la qualité demandée. */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommissionDeliveredItemCountKey {

    @Column(name = "board_id", nullable = false)
    private Long boardId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CommissionType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "minimal_quality", nullable = false)
    private Quality minimalQuality;
}
