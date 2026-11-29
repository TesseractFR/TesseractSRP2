package onl.tesseract.srp.commission.domain.port.userside;

import onl.tesseract.srp.commission.domain.model.board.CommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import onl.tesseract.srp.commission.domain.model.exception.CommissionBoardManagementNotAllowedException;
import onl.tesseract.srp.commission.domain.model.exception.CommissionBoardNotFoundException;
import onl.tesseract.srp.commission.domain.model.exception.InvalidUsageTaxRateException;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionBoardRepository;
import onl.tesseract.srp.common.domain.model.PlayerId;

/** Change la taxe d'usage d'un tableau de guilde. */
public class CommissionBoardTaxService {
    private final CommissionBoardRepository commissionBoardRepository;
    private final CommissionBoardService commissionBoardService;
    private final CommissionBoardAccessService commissionBoardAccessService;

    public CommissionBoardTaxService(CommissionBoardRepository commissionBoardRepository, CommissionBoardService commissionBoardService,
                                     CommissionBoardAccessService commissionBoardAccessService) {
        this.commissionBoardRepository = commissionBoardRepository;
        this.commissionBoardService = commissionBoardService;
        this.commissionBoardAccessService = commissionBoardAccessService;
    }

    /**
     * Change le taux de taxe d'usage, gratuitement. Le nouveau taux s'applique aux livraisons suivantes.
     *
     * @param usageTaxPercent nouveau taux, en pourcentage
     * @throws CommissionBoardNotFoundException si le tableau n'existe pas
     * @throws CommissionBoardManagementNotAllowedException si le joueur ne peut pas gérer le tableau
     * @throws InvalidUsageTaxRateException si le taux sort de l'intervalle autorisé
     */
    public void changeUsageTax(PlayerId player, CommissionBoardId boardId, int usageTaxPercent) {
        CommissionBoard commissionBoard = commissionBoardService.getBoard(boardId);
        if (!commissionBoardAccessService.canManageBoard(player, commissionBoard)) {
            throw new CommissionBoardManagementNotAllowedException(player, boardId);
        }
        commissionBoard.changeUsageTax(new UsageTaxRate(usageTaxPercent));
        commissionBoardRepository.save(commissionBoard);
    }
}
