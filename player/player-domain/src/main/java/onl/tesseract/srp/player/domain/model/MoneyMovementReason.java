package onl.tesseract.srp.player.domain.model;

import lombok.NonNull;

/** Motif d'un mouvement d'argent, choisi par le module qui le demande. Le détail peut être vide. */
public record MoneyMovementReason(@NonNull String reason, @NonNull String subReason, @NonNull String detail) {
}
