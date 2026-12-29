package onl.tesseract.srp.player.domain.model;

import lombok.Getter;
import lombok.Setter;
import onl.tesseract.srp.common.domain.model.AccountId;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.domain.model.exception.NotEnoughIlluminationPointsException;

import static onl.tesseract.srp.player.domain.model.PlayerRank.*;

@Getter
public class SrpPlayer {
    private final PlayerId uniqueId;
    @Setter
    private PlayerRank rank;
    private final AccountId accountId;
    private int illuminationPoints;
    @Setter
    private String titleID;

    public SrpPlayer(PlayerId uniqueId, PlayerRank rank, AccountId accountId, String titleID, int illuminationPoints) {
        this.uniqueId = uniqueId;
        this.rank = rank;
        this.accountId = accountId;
        this.titleID = titleID;
        this.illuminationPoints = illuminationPoints;
    }

    public SrpPlayer(PlayerId uniqueId, AccountId accountId) {
        this(uniqueId, Survivant, accountId, Survivant.getTitle().getId(), 0);
    }

    public int addIlluminationPoints(int amount) {
        if (illuminationPoints + amount < 0)
            throw new NotEnoughIlluminationPointsException("Illumination points cannot go below 0 " +
                    "(adding " + amount + " to " + illuminationPoints + ")");
        illuminationPoints += amount;
        return illuminationPoints;
    }

}

