package onl.tesseract.srp.economy.domain.model;

import lombok.NonNull;

import java.util.UUID;

/** Identifiant d'un compte. */
public record AccountId(@NonNull UUID value) {
}
