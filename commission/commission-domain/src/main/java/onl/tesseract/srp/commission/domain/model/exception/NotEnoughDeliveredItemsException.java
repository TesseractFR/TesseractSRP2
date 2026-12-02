package onl.tesseract.srp.commission.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardDeliveryRequirement;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;

/** Le tableau n'a pas encore reçu assez de livraisons pour monter de tier. */
@Getter
public final class NotEnoughDeliveredItemsException extends CommissionException {
    private final transient CommissionBoardId boardId;
    private final transient CommissionBoardDeliveryRequirement requirement;
    private final transient ItemQuantity deliveredItemCount;

    public NotEnoughDeliveredItemsException(CommissionBoardId boardId, CommissionBoardDeliveryRequirement requirement,
                                            ItemQuantity deliveredItemCount) {
        super("Le tableau " + boardId.value() + " a reçu " + deliveredItemCount.value() + " items " + requirement.type()
                + " de qualité " + requirement.minimalQuality() + " ou mieux, il en faut " + requirement.itemCount().value());
        this.boardId = boardId;
        this.requirement = requirement;
        this.deliveredItemCount = deliveredItemCount;
    }
}
