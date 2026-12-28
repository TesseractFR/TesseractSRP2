package onl.tesseract.srp.economy.domain.model.transaction;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.economy.domain.model.AccountId;

import java.time.Instant;

/**
 * Trace d'un mouvement d'argent.
 *
 * @param source      compte qui paie, ou {@link AccountId#SERVER}
 * @param destination compte qui reçoit, ou {@link AccountId#SERVER}
 * @param detail      précision libre, qui peut être vide
 */
public record Transaction(@NonNull AccountId source, @NonNull AccountId destination, @NonNull MoneyValue amount,
                          @NonNull TransactionReason reason, @NonNull TransactionSubReason subReason, @NonNull String detail,
                          @NonNull Instant occurredAt) {

    /** Vérifie que l'argent change de mains. */
    public Transaction {
        if (source.equals(destination)) {
            throw new IllegalArgumentException("La source et la destination d'une transaction doivent être différentes");
        }
    }
}
