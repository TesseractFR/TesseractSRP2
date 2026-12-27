package onl.tesseract.srp.economy.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.economy.domain.model.Account;
import onl.tesseract.srp.economy.domain.model.AccountBalance;
import onl.tesseract.srp.economy.domain.model.AccountId;
import onl.tesseract.srp.economy.domain.port.serverside.AccountRepository;

/** Création des comptes. */
public class AccountCreationService {
    private final AccountRepository accountRepository;

    public AccountCreationService(@NonNull AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /**
     * Crée un compte vide.
     *
     * @return l'identifiant du compte, à garder par son titulaire
     */
    public AccountId createAccount() {
        Account account = new Account(AccountId.generate(), AccountBalance.zero());
        accountRepository.save(account);
        return account.getId();
    }
}
