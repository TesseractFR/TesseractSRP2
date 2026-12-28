package onl.tesseract.srp.economy.adapter.serverside.jpa;

import onl.tesseract.srp.economy.adapter.serverside.jpa.entity.TransactionEntity;
import onl.tesseract.srp.economy.domain.model.transaction.Transaction;
import org.springframework.stereotype.Component;

/** Convertit les transactions du domaine vers la table {@code t_economy_transaction}. */
@Component
public class TransactionMapper {

    public TransactionEntity toEntity(Transaction transaction) {
        TransactionEntity entity = new TransactionEntity();
        entity.setSourceId(transaction.source().value());
        entity.setDestinationId(transaction.destination().value());
        entity.setAmount(transaction.amount().value());
        entity.setReason(transaction.reason().value());
        entity.setSubReason(transaction.subReason().value());
        entity.setDetail(transaction.detail());
        entity.setOccurredAt(transaction.occurredAt());
        return entity;
    }
}
