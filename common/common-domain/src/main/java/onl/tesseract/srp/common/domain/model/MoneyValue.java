package onl.tesseract.srp.common.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/** Montant en lys, positif ou nul. */
public record MoneyValue(BigDecimal value) {

    /** Vérifie que le montant est renseigné et qu'il n'est pas négatif. */
    public MoneyValue {
        Objects.requireNonNull(value, "Le montant ne peut pas être null.");
        if (value.signum() < 0) {
            throw new IllegalArgumentException("Le montant ne peut pas être négatif : " + value);
        }
    }

    public static MoneyValue of(int value) {
        return new MoneyValue(BigDecimal.valueOf(value));
    }


    public MoneyValue multiply(MoneyValue moneyValue) {
        return new MoneyValue(value.multiply(moneyValue.value()));
    }
}
