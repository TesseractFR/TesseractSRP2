package onl.tesseract.srp.commission.domain.model.board;

import lombok.Getter;
import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;

import java.util.List;

/**
 * Tableau de commissions : celui du spawn, ou celui d'une guilde. La pose du tableau dans le monde est gérée par
 * le moteur des structures.
 */
@Getter
public abstract sealed class CommissionBoard permits SpawnCommissionBoard, GuildCommissionBoard {
    private final CommissionBoardId id;
    private CommissionBoardLevels levels;

    protected CommissionBoard(@NonNull CommissionBoardId id, @NonNull CommissionBoardLevels levels) {
        this.id = id;
        this.levels = levels;
    }

    /** @return les parties du tableau, toujours avec la partie publique */
    public abstract List<CommissionBoardPart> findAllParts();

    /** @return la taxe d'usage due sur ce montant par un joueur hors de la guilde propriétaire */
    public abstract MoneyValue computeUsageTaxOn(MoneyValue amount);

    /** Remplace les niveaux, quand le tableau est amélioré ou suit la configuration. */
    protected void changeLevels(@NonNull CommissionBoardLevels newLevels) {
        levels = newLevels;
    }
}
