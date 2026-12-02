package onl.tesseract.srp.market.domain.model.exception;

import lombok.Getter;
import onl.tesseract.srp.market.domain.model.auction.ContractId;

/** Parchemin dont le contrat a expiré ou n'existe plus : il ne se vend plus. */
@Getter
public final class InvalidContractScrollException extends MarketException {
    private final transient ContractId contractId;

    public InvalidContractScrollException(ContractId contractId) {
        super("Le parchemin du contrat " + contractId.value() + " n'est plus valide");
        this.contractId = contractId;
    }
}
