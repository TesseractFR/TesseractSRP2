package onl.tesseract.srp.economy.domain.model;

import lombok.Getter;
import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.AccountId;
import onl.tesseract.srp.common.domain.model.MoneyValue;

/** Compte et son solde. */
@Getter
public class Account {
    private final AccountId id;
    private AccountBalance balance;

    public Account(@NonNull AccountId id, @NonNull AccountBalance balance) {
        this.id = id;
        this.balance = balance;
    }

    /** Ajoute le montant au solde. */
    public void deposit(@NonNull MoneyValue amount) {
        balance = balance.add(amount);
    }

    /** Retire le montant du solde, qui peut devenir négatif. */
    public void withdraw(@NonNull MoneyValue amount) {
        balance = balance.subtract(amount);
    }
}
