package onl.tesseract.srp.market.adapter.serverside.contract;

import onl.tesseract.srp.market.domain.model.auction.ContractId;

/** Convertit l'identifiant de contrat du marché en celui du module contrat, et inversement. */
public final class ContractIdMapper {

    private ContractIdMapper() {
    }

    public static onl.tesseract.srp.contract.domain.model.contract.ContractId toContractModule(ContractId contractId) {
        return new onl.tesseract.srp.contract.domain.model.contract.ContractId(contractId.value());
    }

    public static ContractId toMarket(onl.tesseract.srp.contract.domain.model.contract.ContractId contractId) {
        return new ContractId(contractId.value());
    }
}
