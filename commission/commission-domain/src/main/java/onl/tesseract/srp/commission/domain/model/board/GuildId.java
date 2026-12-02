package onl.tesseract.srp.commission.domain.model.board;

import lombok.NonNull;

import java.util.UUID;

/** Identifiant de la guilde propriétaire d'un tableau. */
public record GuildId(@NonNull UUID value) {
}
