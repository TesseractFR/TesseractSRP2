package onl.tesseract.srp.economy.domain.model;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;

import java.math.BigDecimal;

/** Solde d'un compte en lys, qui peut être négatif. */
public record AccountBalance(@NonNull BigDecimal value) {

    public static AccountBalance zero() {
        return new AccountBalance(BigDecimal.ZERO);
    }

    public AccountBalance add(@NonNull MoneyValue amount) {
        return new AccountBalance(value.add(amount.value()));
    }

    public AccountBalance subtract(@NonNull MoneyValue amount) {
        return new AccountBalance(value.subtract(amount.value()));
    }
}
