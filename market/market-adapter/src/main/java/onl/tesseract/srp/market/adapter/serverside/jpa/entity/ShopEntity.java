package onl.tesseract.srp.market.adapter.serverside.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.NoArgsConstructor;
import onl.tesseract.srp.market.domain.model.shop.ShopMode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * Shop persisté dans la table {@code t_market_shops}. Un seul des deux propriétaires est renseigné :
 * le joueur pour un shop de campement, la guilde pour un shop de guilde.
 */
@Entity
@Data
@NoArgsConstructor
@Table(name = "t_market_shops", uniqueConstraints = @UniqueConstraint(columnNames = {"world", "x", "y", "z"}))
public class ShopEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "owner_player_uuid", length = 36)
    private UUID ownerPlayerUuid;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "owner_guild_uuid", length = 36)
    private UUID ownerGuildUuid;

    @Column(nullable = false)
    private String world;

    @Column(nullable = false)
    private int x;

    @Column(nullable = false)
    private int y;

    @Column(nullable = false)
    private int z;

    @Column(nullable = false)
    private String material;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ShopMode mode;

    @Column(name = "unit_price", nullable = false)
    private int unitPrice;
}
