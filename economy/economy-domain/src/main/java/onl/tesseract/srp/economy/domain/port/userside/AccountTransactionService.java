package onl.tesseract.srp.economy.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.economy.domain.model.Account;
import onl.tesseract.srp.economy.domain.model.AccountBalance;
import onl.tesseract.srp.economy.domain.model.AccountId;
import onl.tesseract.srp.economy.domain.model.exception.AccountNotFoundException;
import onl.tesseract.srp.economy.domain.model.exception.SameAccountTransferException;
import onl.tesseract.srp.economy.domain.model.transaction.Transaction;
import onl.tesseract.srp.economy.domain.model.transaction.TransactionReason;
import onl.tesseract.srp.economy.domain.model.transaction.TransactionSubReason;
import onl.tesseract.srp.economy.domain.port.serverside.AccountRepository;
import onl.tesseract.srp.economy.domain.port.serverside.TransactionRepository;

import java.time.Clock;

/**
 * Mouvements d'argent et consultation du solde des comptes. Chaque mouvement enregistre l'argent, puis sa
 * {@link Transaction} dans l'historique.
 * <p>
 * Ce sont deux enregistrements séparés. Si celui de l'argent échoue, l'historique n'est pas écrit. Si celui de
 * l'historique échoue, l'exception est levée mais l'argent reste déplacé.
 */
public class AccountTransactionService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final Clock clock;

    public AccountTransactionService(@NonNull AccountRepository accountRepository, @NonNull TransactionRepository transactionRepository,
                                     @NonNull Clock clock) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.clock = clock;
    }

    /**
     * Déplace de l'argent d'un compte à un autre.
     *
     * @throws SameAccountTransferException si les deux comptes sont le même
     * @throws AccountNotFoundException si l'un des comptes n'existe pas
     */
    public void transfer(@NonNull AccountId source, @NonNull AccountId destination, @NonNull MoneyValue amount,
                         @NonNull TransactionReason reason, @NonNull TransactionSubReason subReason, @NonNull String detail) {
        if (source.equals(destination)) {
            throw new SameAccountTransferException(source);
        }
        Account sourceAccount = accountRepository.getById(source);
        Account destinationAccount = accountRepository.getById(destination);
        Transaction transaction = new Transaction(source, destination, amount, reason, subReason, detail, clock.instant());
        sourceAccount.withdraw(amount);
        destinationAccount.deposit(amount);
        accountRepository.saveTransfer(sourceAccount, destinationAccount);
        transactionRepository.save(transaction);
    }

    /**
     * Ajoute au compte de l'argent donné par le système. La source de la transaction est {@link AccountId#SERVER}.
     *
     * @throws AccountNotFoundException si le compte n'existe pas
     */
    public void credit(@NonNull AccountId accountId, @NonNull MoneyValue amount, @NonNull TransactionReason reason,
                       @NonNull TransactionSubReason subReason, @NonNull String detail) {
        Account account = accountRepository.getById(accountId);
        Transaction transaction = new Transaction(AccountId.SERVER, accountId, amount, reason, subReason, detail, clock.instant());
        account.deposit(amount);
        accountRepository.save(account);
        transactionRepository.save(transaction);
    }

    /**
     * Retire du compte de l'argent repris par le système. La destination de la transaction est {@link AccountId#SERVER}.
     *
     * @throws AccountNotFoundException si le compte n'existe pas
     */
    public void debit(@NonNull AccountId accountId, @NonNull MoneyValue amount, @NonNull TransactionReason reason,
                      @NonNull TransactionSubReason subReason, @NonNull String detail) {
        Account account = accountRepository.getById(accountId);
        Transaction transaction = new Transaction(accountId, AccountId.SERVER, amount, reason, subReason, detail, clock.instant());
        account.withdraw(amount);
        accountRepository.save(account);
        transactionRepository.save(transaction);
    }

    /** @throws AccountNotFoundException si le compte n'existe pas */
    public AccountBalance getBalance(@NonNull AccountId accountId) {
        return accountRepository.getById(accountId).getBalance();
    }
}
