package onl.tesseract.srp.common.domain.model.item;

import lombok.NonNull;

// TODO utiliser aussi dans le module contrat pour ses quantités (Contract, PlayerMaterialPort...).
/** Nombre d'items, positif ou nul. */
public record ItemQuantity(int value) {

    /** Vérifie que la quantité n'est pas négative. */
    public ItemQuantity {
        if (value < 0) {
            throw new IllegalArgumentException("Une quantité d'items ne peut pas être négative : " + value);
        }
    }

    /** @return {@code true} s'il n'y a aucun item */
    public boolean isZero() {
        return value == 0;
    }

    /** @return {@code true} si cette quantité est strictement plus petite que l'autre */
    public boolean isLessThan(@NonNull ItemQuantity other) {
        return value < other.value;
    }

    /** @return la plus petite des deux quantités */
    public ItemQuantity min(@NonNull ItemQuantity other) {
        return isLessThan(other) ? this : other;
    }

    public ItemQuantity add(ItemQuantity itemQuantity) {
        return new ItemQuantity(this.value + itemQuantity.value);
    }
}
