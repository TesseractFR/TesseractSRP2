package onl.tesseract.srp.commission.domain.port.serverside;

import onl.tesseract.srp.commission.domain.model.board.CommissionBoardUpgradeStep;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardUpgradeType;

import java.util.Optional;

/** Port d'accès aux paliers d'amélioration des tableaux de guilde. */
public interface CommissionBoardUpgradeRepository {
    /**
     * @param upgradeLevel niveau à atteindre
     * @return le palier, ou {@link Optional#empty()} si ce niveau n'existe pas : l'amélioration est au maximum
     */
    Optional<CommissionBoardUpgradeStep> findUpgradeStep(CommissionBoardUpgradeType upgradeType, int upgradeLevel);
}
