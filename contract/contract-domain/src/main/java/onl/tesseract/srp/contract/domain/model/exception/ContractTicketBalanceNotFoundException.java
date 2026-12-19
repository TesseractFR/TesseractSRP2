package onl.tesseract.srp.contract.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.common.domain.model.PlayerId;

/**
 * Aucun solde de tickets n'est enregistré pour ce joueur.
 */
@Getter
public class ContractTicketBalanceNotFoundException extends RuntimeException {

    private final PlayerId playerId;

    public ContractTicketBalanceNotFoundException(PlayerId playerId) {
        super("Contract ticket balance not found: " + playerId);
        this.playerId = playerId;
    }
}
