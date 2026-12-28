package onl.tesseract.srp.economy.domain.model;

import lombok.NonNull;

import java.util.UUID;

/** Identifiant d'un compte. */
public record AccountId(@NonNull UUID value) {
    /** Le serveur : il donne ou reprend de l'argent, mais n'a pas de compte. */
    public static final AccountId SERVER = new AccountId(new UUID(0, 0));

    /** @return un nouvel identifiant, différent de tous les autres */
    public static AccountId generate() {
        return new AccountId(UUID.randomUUID());
    }
}
