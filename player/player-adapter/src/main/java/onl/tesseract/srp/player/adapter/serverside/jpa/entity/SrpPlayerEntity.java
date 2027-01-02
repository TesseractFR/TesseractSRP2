package onl.tesseract.srp.player.adapter.serverside.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import onl.tesseract.srp.common.domain.model.AccountId;
import onl.tesseract.srp.player.domain.model.PlayerRank;
import onl.tesseract.srp.player.domain.model.SrpPlayer;
import onl.tesseract.srp.common.domain.model.PlayerId;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "t_srp_player")
public class SrpPlayerEntity {
    @Id
    private UUID uuid;

    @Column(name = "player_rank")
    @Enumerated(EnumType.STRING)
    private PlayerRank rank;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "account_id", nullable = false, length = 36)
    private UUID accountId;

    private String titleId;
    private int illuminationPoints;

    public SrpPlayerEntity() {}

    public SrpPlayerEntity(UUID uuid, PlayerRank rank, UUID accountId, String titleId, int illuminationPoints) {
        this.uuid = uuid;
        this.rank = rank;
        this.accountId = accountId;
        this.titleId = titleId;
        this.illuminationPoints = illuminationPoints;
    }

    public SrpPlayer toDomain() {
        return new SrpPlayer(new PlayerId(uuid), rank, new AccountId(accountId), titleId, illuminationPoints);
    }

    public static SrpPlayerEntity fromDomain(SrpPlayer srpPlayer) {
        return new SrpPlayerEntity(srpPlayer.getUniqueId().value(), srpPlayer.getRank(), srpPlayer.getAccountId().value(),
                srpPlayer.getTitleID(), srpPlayer.getIlluminationPoints());
    }
}
