package onl.tesseract.srp.common.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/** Montant en lys, positif ou nul. */
public record MoneyValue(BigDecimal value) {

    /** Vérifie que le montant est renseigné et qu'il n'est pas négatif. */
    public MoneyValue {
        Objects.requireNonNull(value, "value");
        if (value.signum() < 0) {
            throw new IllegalArgumentException("value must not be negative");
        }
    }

    public static MoneyValue of(int value) {
        return new MoneyValue(BigDecimal.valueOf(value));
    }


    public MoneyValue multiply(MoneyValue moneyValue) {
        return new MoneyValue(value.multiply(moneyValue.value()));
    }
}
