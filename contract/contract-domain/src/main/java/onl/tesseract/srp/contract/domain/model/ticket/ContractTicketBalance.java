package onl.tesseract.srp.contract.domain.model.ticket;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;

/**
 * Solde de tickets de contrat d'un joueur.
 *
 * @param playerId le joueur
 * @param tickets  le nombre de tickets
 */
public record ContractTicketBalance(@NonNull PlayerId playerId, int tickets) {

    /**
     * @return le solde avec {@code amount} tickets de plus (de moins si {@code amount} est négatif)
     */
    public ContractTicketBalance add(int amount) {
        return new ContractTicketBalance(playerId, tickets + amount);
    }
}
