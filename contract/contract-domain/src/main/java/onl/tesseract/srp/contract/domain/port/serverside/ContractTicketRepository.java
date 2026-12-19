package onl.tesseract.srp.contract.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.Repository;
import onl.tesseract.srp.contract.domain.model.ticket.ContractTicketBalance;

/**
 * Port de persistance du solde de tickets de contrat des joueurs. {@link #findById} renvoie vide pour
 * un joueur qui n'a jamais eu de solde.
 */
public interface ContractTicketRepository extends Repository<ContractTicketBalance, PlayerId> {
}
