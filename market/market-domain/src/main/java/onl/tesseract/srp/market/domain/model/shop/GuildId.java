package onl.tesseract.srp.market.domain.model.shop;

import lombok.NonNull;

import java.util.UUID;

/** Identifiant de la guilde propriétaire d'un shop. */
public record GuildId(@NonNull UUID value) {
}
