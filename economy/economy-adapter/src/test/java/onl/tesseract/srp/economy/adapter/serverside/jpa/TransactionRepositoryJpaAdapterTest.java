package onl.tesseract.srp.economy.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.economy.adapter.serverside.jpa.repository.TransactionJpaRepository;
import onl.tesseract.srp.economy.domain.model.AccountId;
import onl.tesseract.srp.economy.domain.model.transaction.Transaction;
import onl.tesseract.srp.economy.domain.model.transaction.TransactionReason;
import onl.tesseract.srp.economy.domain.model.transaction.TransactionSubReason;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class TransactionRepositoryJpaAdapterTest {

    @Test
    void save_addsTheTransactionToTheHistory() {
        TransactionJpaRepository transactionJpaRepository = mock(TransactionJpaRepository.class);
        TransactionMapper transactionMapper = new TransactionMapper();
        Transaction transaction = new Transaction(AccountId.SERVER, AccountId.generate(), MoneyValue.of(30),
                new TransactionReason("MARKET"), new TransactionSubReason("SHOP_TRADE"), "", Instant.EPOCH);

        new TransactionRepositoryJpaAdapter(transactionJpaRepository, transactionMapper).save(transaction);

        verify(transactionJpaRepository).save(transactionMapper.toEntity(transaction));
    }
}
