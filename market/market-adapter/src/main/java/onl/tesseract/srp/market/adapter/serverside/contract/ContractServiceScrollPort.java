package onl.tesseract.srp.market.adapter.serverside.contract;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import onl.tesseract.srp.contract.domain.port.userside.ContractScrollService;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.port.serverside.auction.ContractScrollPort;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Vérifie les parchemins vendus à l'hôtel des ventes au moyen de {@link ContractScrollService} : un parchemin vaut
 * quelque chose tant que son contrat existe et n'a pas expiré.
 */
@Component
public class ContractServiceScrollPort implements ContractScrollPort {

    private final ContractScrollService contractScrollService;

    public ContractServiceScrollPort(ContractScrollService contractScrollService) {
        this.contractScrollService = contractScrollService;
    }

    @Override
    public boolean isValid(ContractId contractId) {
        return findValidContract(contractId).isPresent();
    }

    @Override
    public Optional<MoneyValue> findReward(ContractId contractId) {
        return findValidContract(contractId).map(Contract::reward);
    }

    private Optional<Contract> findValidContract(ContractId contractId) {
        return contractScrollService.findValidContract(ContractIdMapper.toContractModule(contractId));
    }
}
