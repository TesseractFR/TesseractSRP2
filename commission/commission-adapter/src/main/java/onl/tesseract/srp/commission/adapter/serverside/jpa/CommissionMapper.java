package onl.tesseract.srp.commission.adapter.serverside.jpa;

import onl.tesseract.srp.commission.adapter.serverside.jpa.entity.CommissionEntity;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.commission.Commission;
import onl.tesseract.srp.commission.domain.model.commission.CommissionDraft;
import onl.tesseract.srp.commission.domain.model.commission.CommissionId;
import onl.tesseract.srp.commission.domain.model.commission.CommissionItem;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import org.springframework.stereotype.Component;

/** Convertit les commissions du domaine en entités JPA et inversement. */
@Component
public class CommissionMapper {

    /** @return une entité sans identifiant ni livraison, que la base complète à l'insertion */
    public CommissionEntity toEntity(CommissionDraft draft) {
        CommissionEntity entity = new CommissionEntity();
        entity.setBoardId(draft.boardId().value());
        entity.setPart(draft.part());
        entity.setType(draft.type());
        entity.setMaterial(draft.material().value());
        entity.setQuantity(draft.quantity().value());
        entity.setDeliveredQuantity(0);
        entity.setMinimalQuality(draft.minimalQuality());
        entity.setReward(draft.reward().value());
        return entity;
    }

    /** @return l'entité d'une commission déjà enregistrée, avec son identifiant et sa livraison */
    public CommissionEntity toEntity(Commission commission) {
        CommissionEntity entity = new CommissionEntity();
        entity.setId(commission.id().value());
        entity.setBoardId(commission.boardId().value());
        entity.setPart(commission.part());
        entity.setType(commission.type());
        entity.setMaterial(commission.item().materialName().value());
        entity.setQuantity(commission.quantity().value());
        entity.setDeliveredQuantity(commission.deliveredQuantity().value());
        entity.setMinimalQuality(commission.item().quality());
        entity.setReward(commission.reward().value());
        return entity;
    }

    public Commission toDomain(CommissionEntity entity) {
        return new Commission(new CommissionId(entity.getId()), new CommissionBoardId(entity.getBoardId()), entity.getPart(),
                entity.getType(), new CommissionItem(new MaterialName(entity.getMaterial()), entity.getMinimalQuality()),
                new ItemQuantity(entity.getQuantity()), new ItemQuantity(entity.getDeliveredQuantity()), new MoneyValue(entity.getReward()));
    }
}
