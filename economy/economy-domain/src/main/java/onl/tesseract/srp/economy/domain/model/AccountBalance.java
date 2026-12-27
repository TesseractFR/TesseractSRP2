package onl.tesseract.srp.economy.domain.model;

import lombok.NonNull;

import java.math.BigDecimal;

/** Solde d'un compte en lys, qui peut être négatif. */
public record AccountBalance(@NonNull BigDecimal value) {
}
