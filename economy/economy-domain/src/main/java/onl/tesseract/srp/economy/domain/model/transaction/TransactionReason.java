package onl.tesseract.srp.economy.domain.model.transaction;

import lombok.NonNull;

/** Motif d'une transaction, choisi par le module qui la demande. */
public record TransactionReason(@NonNull String value) {

    /** Vérifie que le texte n'est pas vide. */
    public TransactionReason {
        if (value.isBlank()) {
            throw new IllegalArgumentException("Le motif d'une transaction ne peut pas être vide");
        }
    }
}
