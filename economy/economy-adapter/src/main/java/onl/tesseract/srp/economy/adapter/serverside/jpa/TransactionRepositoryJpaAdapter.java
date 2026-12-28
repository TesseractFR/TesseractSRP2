package onl.tesseract.srp.economy.adapter.serverside.jpa;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import onl.tesseract.srp.economy.adapter.serverside.jpa.repository.TransactionJpaRepository;
import onl.tesseract.srp.economy.domain.model.transaction.Transaction;
import onl.tesseract.srp.economy.domain.port.serverside.TransactionRepository;
import org.springframework.stereotype.Component;

/** Ajoute les transactions à la table {@code t_economy_transaction}. Elles ne sont pas mises en cache. */
@Component
@RequiredArgsConstructor
public class TransactionRepositoryJpaAdapter implements TransactionRepository {
    private final TransactionJpaRepository transactionJpaRepository;
    private final TransactionMapper transactionMapper;

    @Override
    public void save(@NonNull Transaction transaction) {
        transactionJpaRepository.save(transactionMapper.toEntity(transaction));
    }
}
