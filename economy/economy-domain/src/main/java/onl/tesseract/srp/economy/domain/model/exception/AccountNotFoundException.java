package onl.tesseract.srp.economy.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.economy.domain.model.AccountId;

/** Le compte n'existe pas. */
@Getter
public class AccountNotFoundException extends RuntimeException {
    private final AccountId accountId;

    public AccountNotFoundException(AccountId accountId) {
        super("Le compte " + accountId.value() + " n'existe pas");
        this.accountId = accountId;
    }
}
