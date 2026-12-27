package onl.tesseract.srp.economy.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.economy.domain.model.Account;
import onl.tesseract.srp.economy.domain.model.AccountBalance;
import onl.tesseract.srp.economy.domain.model.AccountId;
import onl.tesseract.srp.economy.domain.model.exception.AccountNotFoundException;
import onl.tesseract.srp.economy.domain.model.exception.SameAccountTransferException;
import onl.tesseract.srp.economy.domain.port.serverside.AccountRepository;

/** Mouvements d'argent et consultation du solde des comptes. */
public class AccountTransactionService {
    private final AccountRepository accountRepository;

    public AccountTransactionService(@NonNull AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /**
     * Déplace de l'argent d'un compte à un autre.
     *
     * @throws SameAccountTransferException si les deux comptes sont le même
     * @throws AccountNotFoundException si l'un des comptes n'existe pas
     */
    public void transfer(@NonNull AccountId source, @NonNull AccountId destination, @NonNull MoneyValue amount) {
        if (source.equals(destination)) {
            throw new SameAccountTransferException(source);
        }
        Account sourceAccount = accountRepository.getById(source);
        Account destinationAccount = accountRepository.getById(destination);
        sourceAccount.withdraw(amount);
        destinationAccount.deposit(amount);
        accountRepository.saveTransfer(sourceAccount, destinationAccount);
    }

    /**
     * Ajoute au compte de l'argent donné par le système.
     *
     * @throws AccountNotFoundException si le compte n'existe pas
     */
    public void credit(@NonNull AccountId accountId, @NonNull MoneyValue amount) {
        Account account = accountRepository.getById(accountId);
        account.deposit(amount);
        accountRepository.save(account);
    }

    /**
     * Retire du compte de l'argent repris par le système.
     *
     * @throws AccountNotFoundException si le compte n'existe pas
     */
    public void debit(@NonNull AccountId accountId, @NonNull MoneyValue amount) {
        Account account = accountRepository.getById(accountId);
        account.withdraw(amount);
        accountRepository.save(account);
    }

    /** @throws AccountNotFoundException si le compte n'existe pas */
    public AccountBalance getBalance(@NonNull AccountId accountId) {
        return accountRepository.getById(accountId).getBalance();
    }
}
