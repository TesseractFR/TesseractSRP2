package onl.tesseract.srp.commission.adapter.serverside.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Nombre d'items livrés sur un tableau, par type de commission et par qualité demandée, dans la table
 * {@code t_commission_delivered_items}. Il sert aux conditions du tier du tableau.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "t_commission_delivered_items")
public class CommissionDeliveredItemCountEntity {

    @EmbeddedId
    private CommissionDeliveredItemCountKey id;

    @Column(name = "item_count", nullable = false)
    private int itemCount;
}
