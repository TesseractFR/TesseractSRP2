package onl.tesseract.srp.economy.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.economy.domain.model.AccountId;

/** Un compte ne peut pas transférer de l'argent vers lui-même. */
@Getter
public class SameAccountTransferException extends RuntimeException {
    private final AccountId accountId;

    public SameAccountTransferException(AccountId accountId) {
        super("Le compte " + accountId.value() + " ne peut pas transférer de l'argent vers lui-même");
        this.accountId = accountId;
    }
}
