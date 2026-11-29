package onl.tesseract.srp.commission.domain.model.commission;

import lombok.NonNull;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.common.domain.model.MoneyValue;

/**
 * Ce qu'un joueur livre à une commission et ce que la livraison rapporte. Les montants peuvent valoir
 * zéro quand la part livrée est trop petite pour rapporter une unité.
 *
 * @param playerEarnings          gain du livreur, taxe déduite
 * @param guildTax                taxe d'usage versée à la banque de la guilde, zéro pour un membre ou au spawn
 * @param guildXp                 XP donnée à la guilde propriétaire, zéro au spawn
 * @param isGuildMember           {@code true} si le livreur est membre de la guilde propriétaire
 * @param completesCommission     {@code true} si la livraison termine la commission
 */
public record CommissionDelivery(@NonNull CommissionId commissionId, @NonNull CommissionBoardId boardId,
                                 int itemCount, @NonNull MoneyValue playerEarnings, @NonNull MoneyValue guildTax, int guildXp,
                                 boolean isGuildMember, boolean completesCommission) {

    /** Vérifie que le nombre d'items et l'XP ne sont pas négatifs. */
    public CommissionDelivery {
        if (itemCount < 0) {
            throw new IllegalArgumentException("Le nombre d'items livrés ne peut pas être négatif : " + itemCount);
        }
        if (guildXp < 0) {
            throw new IllegalArgumentException("L'XP de guilde ne peut pas être négative : " + guildXp);
        }
    }

    /** @return {@code true} si le joueur n'a aucun item à livrer */
    public boolean isEmpty() {
        return itemCount == 0;
    }

    /** @return {@code true} si la livraison rapporte quelque chose au livreur */
    public boolean hasPlayerEarnings() {
        return playerEarnings.value().signum() > 0;
    }

    /** @return {@code true} si le livreur paie une taxe à la guilde */
    public boolean hasGuildTax() {
        return guildTax.value().signum() > 0;
    }

    /** @return valeur des items livrés, avant déduction de la taxe */
    public MoneyValue getItemsValue() {
        return new MoneyValue(playerEarnings.value().add(guildTax.value()));
    }
}
