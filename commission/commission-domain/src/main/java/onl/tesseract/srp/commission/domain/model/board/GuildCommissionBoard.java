package onl.tesseract.srp.commission.domain.model.board;

import lombok.Getter;
import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;

import java.util.List;

/** Tableau d'une guilde : il a une partie réservée à ses membres, des améliorations et une taxe d'usage. */
@Getter
public final class GuildCommissionBoard extends CommissionBoard {
    private final GuildId guildId;
    private UsageTaxRate usageTaxRate;

    public GuildCommissionBoard(CommissionBoardId id, @NonNull GuildId guildId, CommissionBoardLevels levels,
                                @NonNull UsageTaxRate usageTaxRate) {
        super(id, levels);
        this.guildId = guildId;
        this.usageTaxRate = usageTaxRate;
    }

    @Override
    public List<CommissionBoardPart> findAllParts() {
        return List.of(CommissionBoardPart.PUBLIC, CommissionBoardPart.GUILD);
    }

    /** @return la taxe au taux du tableau, arrondie à l'unité inférieure */
    @Override
    public MoneyValue computeUsageTaxOn(MoneyValue amount) {
        return usageTaxRate.computeTaxOn(amount);
    }

    /** Monte l'amélioration d'un palier. Le prix et les conditions sont vérifiés par le service. */
    public void upgrade(@NonNull CommissionBoardUpgradeType upgradeType) {
        changeLevels(getLevels().withUpgrade(upgradeType));
    }

    public void changeUsageTax(@NonNull UsageTaxRate newUsageTaxRate) {
        usageTaxRate = newUsageTaxRate;
    }
}
