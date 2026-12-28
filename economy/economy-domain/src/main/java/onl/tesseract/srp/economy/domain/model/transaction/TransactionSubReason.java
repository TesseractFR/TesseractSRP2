package onl.tesseract.srp.economy.domain.model.transaction;

import lombok.NonNull;

/** Sous-motif d'une transaction, choisi par le module qui la demande. */
public record TransactionSubReason(@NonNull String value) {

    /** Vérifie que le texte n'est pas vide. */
    public TransactionSubReason {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Le sous-motif d'une transaction ne peut pas être vide");
        }
    }
}
