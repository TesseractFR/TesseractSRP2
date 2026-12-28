package onl.tesseract.srp.economy.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.economy.adapter.serverside.jpa.entity.TransactionEntity;
import onl.tesseract.srp.economy.domain.model.AccountId;
import onl.tesseract.srp.economy.domain.model.transaction.Transaction;
import onl.tesseract.srp.economy.domain.model.transaction.TransactionReason;
import onl.tesseract.srp.economy.domain.model.transaction.TransactionSubReason;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransactionMapperTest {

    @Test
    void toEntity_copiesTheTransaction() {
        AccountId destination = AccountId.generate();
        Instant occurredAt = Instant.parse("2026-12-28T12:00:00Z");
        Transaction transaction = new Transaction(AccountId.SERVER, destination, MoneyValue.of(30),
                new TransactionReason("CONTRACT"), new TransactionSubReason("REWARD"), "Contrat 12", occurredAt);

        TransactionEntity entity = new TransactionMapper().toEntity(transaction);

        assertEquals(new UUID(0, 0), entity.getSourceId());
        assertEquals(destination.value(), entity.getDestinationId());
        assertEquals(BigDecimal.valueOf(30), entity.getAmount());
        assertEquals("CONTRACT", entity.getReason());
        assertEquals("REWARD", entity.getSubReason());
        assertEquals("Contrat 12", entity.getDetail());
        assertEquals(occurredAt, entity.getOccurredAt());
    }
}
