package onl.tesseract.srp.commission.domain.model.commission;

import lombok.NonNull;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.common.domain.model.MoneyValue;

import java.util.Optional;

/**
 * Ce qu'un joueur livre à une commission et ce que la livraison rapporte. Les montants sont en lys
 * et peuvent valoir zéro quand la part livrée est trop petite pour rapporter une unité. Comme {@link MoneyValue}
 * est strictement positif, les montants sont aussi exposés en {@code Optional<MoneyValue>}, vides quand ils sont nuls.
 *
 * @param playerEarnings          gain du livreur, taxe déduite
 * @param guildTax                taxe d'usage versée à la banque de la guilde, zéro pour un membre ou au spawn
 * @param guildXp                 XP donnée à la guilde propriétaire, zéro au spawn
 * @param isGuildMember           {@code true} si le livreur est membre de la guilde propriétaire
 * @param completesCommission     {@code true} si la livraison termine la commission
 */
public record CommissionDelivery(@NonNull CommissionId commissionId, @NonNull CommissionBoardId boardId,
                                 int itemCount, int playerEarnings, int guildTax, int guildXp,
                                 boolean isGuildMember, boolean completesCommission) {

    /** Vérifie que le nombre d'items, les montants et l'XP ne sont pas négatifs. */
    public CommissionDelivery {
        if (itemCount < 0) {
            throw new IllegalArgumentException("Le nombre d'items livrés ne peut pas être négatif : " + itemCount);
        }
        if (playerEarnings < 0) {
            throw new IllegalArgumentException("Le gain du livreur ne peut pas être négatif : " + playerEarnings);
        }
        if (guildTax < 0) {
            throw new IllegalArgumentException("La taxe de la guilde ne peut pas être négative : " + guildTax);
        }
        if (guildXp < 0) {
            throw new IllegalArgumentException("L'XP de guilde ne peut pas être négative : " + guildXp);
        }
    }

    /** @return {@code true} si le joueur n'a aucun item à livrer */
    public boolean isEmpty() {
        return itemCount == 0;
    }

    /** @return valeur des items livrés, avant déduction de la taxe */
    public int getItemsValue() {
        return playerEarnings + guildTax;
    }

    /** @return gain du livreur, ou {@link Optional#empty()} s'il est nul */
    public Optional<MoneyValue> findPlayerEarnings() {
        return toMoneyValue(playerEarnings);
    }

    /** @return taxe versée à la guilde, ou {@link Optional#empty()} si elle est nulle */
    public Optional<MoneyValue> findGuildTax() {
        return toMoneyValue(guildTax);
    }

    private static Optional<MoneyValue> toMoneyValue(int amount) {
        return amount > 0 ? Optional.of(MoneyValue.of(amount)) : Optional.empty();
    }
}
