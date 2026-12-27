package onl.tesseract.srp.economy.domain.model;

import lombok.NonNull;

/** Compte et son solde. */
public record Account(@NonNull AccountId id, @NonNull AccountBalance balance) {
}
