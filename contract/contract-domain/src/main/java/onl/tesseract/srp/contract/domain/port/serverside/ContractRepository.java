package onl.tesseract.srp.contract.domain.port.serverside;

import onl.tesseract.srp.common.domain.port.serverside.Repository;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import onl.tesseract.srp.contract.domain.model.contract.ContractDraft;
import onl.tesseract.srp.contract.domain.model.contract.ContractId;

import java.time.Instant;

/**
 * Port de persistance des contrats. {@link #findById} renvoie vide pour un contrat qui n'existe pas ou a été
 * supprimé ; {@link #getById} lève alors {@link onl.tesseract.srp.contract.domain.model.exception.ContractNotFoundException}.
 */
public interface ContractRepository extends Repository<Contract, ContractId> {
    /**
     * Enregistre un contrat généré et lui attribue un identifiant.
     *
     * @param draft contrat à enregistrer
     * @return le contrat enregistré, avec son identifiant
     */
    Contract create(ContractDraft draft);

    /**
     * Supprime les contrats dont la date d'expiration est atteinte à l'instant indiqué.
     *
     * @return nombre de contrats supprimés
     */
    int deleteExpired(Instant now);
}
