package onl.tesseract.srp.market.adapter.serverside.contract;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import onl.tesseract.srp.contract.domain.port.userside.ContractExpirationService;
import onl.tesseract.srp.contract.domain.port.userside.ContractScrollService;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.port.serverside.auction.ContractScrollPort;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Vérifie les parchemins vendus à l'hôtel des ventes au moyen des services du module contrat. */
@Component
public class ContractServiceScrollPort implements ContractScrollPort {

    private final ContractExpirationService contractExpirationService;
    private final ContractScrollService contractScrollService;

    public ContractServiceScrollPort(ContractExpirationService contractExpirationService, ContractScrollService contractScrollService) {
        this.contractExpirationService = contractExpirationService;
        this.contractScrollService = contractScrollService;
    }

    @Override
    public boolean isValid(ContractId contractId) {
        return contractExpirationService.isScrollValid(ContractIdMapper.toContractModule(contractId));
    }

    @Override
    public Optional<MoneyValue> findReward(ContractId contractId) {
        return contractScrollService.findValidContract(ContractIdMapper.toContractModule(contractId)).map(Contract::reward);
    }
}
