package onl.tesseract.srp.economy.domain.port.serverside;

import onl.tesseract.srp.economy.domain.model.transaction.Transaction;

/** Port de persistance de l'historique des transactions, en ajout seulement. */
public interface TransactionRepository {

    void save(Transaction transaction);
}
