package onl.tesseract.srp.mail.domain.model.attachment;

import lombok.NonNull;

import java.util.Arrays;

/**
 * Pile d'items figée au moment de l'envoi, avec sa quantité, son nom et ses enchantements. Le contenu est opaque pour le
 * domaine : seul le port d'inventaire sait le relire.
 */
public record ItemSnapshot(@NonNull byte[] data) {

    public ItemSnapshot {
        if (data.length == 0) {
            throw new IllegalArgumentException("Une pile d'items figée ne peut pas être vide");
        }
        data = data.clone();
    }

    @Override
    public byte[] data() {
        return data.clone();
    }

    /** Un {@code record} compare ses tableaux par référence : deux piles identiques seraient différentes. */
    @Override
    public boolean equals(Object other) {
        return other instanceof ItemSnapshot(byte[] otherData) && Arrays.equals(data, otherData);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(data);
    }

    @Override
    public String toString() {
        return "ItemSnapshot[" + data.length + " octets]";
    }
}
