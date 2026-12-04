package onl.tesseract.srp.commission.domain.model.board;

import onl.tesseract.srp.common.domain.model.MoneyValue;

import java.util.List;

/**
 * Tableau du spawn : il n'a que la partie publique, ne s'améliore pas et ne prélève aucune taxe. Seul son nombre de
 * commissions par type suit la configuration.
 */
public final class SpawnCommissionBoard extends CommissionBoard {
    private static final MoneyValue NO_TAX = MoneyValue.of(0);

    /** Crée le tableau avec ce nombre de commissions par type et les autres niveaux au minimum. */
    public SpawnCommissionBoard(CommissionBoardId id, int slotsPerType) {
        super(id, CommissionBoardLevels.forSpawnBoard(slotsPerType));
    }

    @Override
    public List<CommissionBoardPart> findAllParts() {
        return List.of(CommissionBoardPart.PUBLIC);
    }

    /** @return zéro : le spawn ne prélève aucune taxe */
    @Override
    public MoneyValue computeUsageTaxOn(MoneyValue amount) {
        return NO_TAX;
    }

    /** Fait suivre au tableau le nombre de commissions par type de la configuration. */
    public void changeSlotsPerType(int slotsPerType) {
        changeLevels(CommissionBoardLevels.forSpawnBoard(slotsPerType));
    }
}
