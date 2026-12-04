package onl.tesseract.srp.market.domain.port.userside.auction;

import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.ContractId;
import onl.tesseract.srp.market.domain.model.auction.ContractScroll;
import onl.tesseract.srp.market.domain.model.auction.CustomItemLot;
import onl.tesseract.srp.market.domain.port.serverside.auction.ContractScrollPort;

import java.util.Optional;

/** Repère les parchemins qui ne valent plus rien, parce que leur contrat a expiré ou n'existe plus. */
public class ContractScrollValidityService {
    private final ContractScrollPort contractScrollPort;

    public ContractScrollValidityService(ContractScrollPort contractScrollPort) {
        this.contractScrollPort = contractScrollPort;
    }

    /**
     * @return le contrat si l'objet est un parchemin qui n'est plus valide, ou {@link Optional#empty()} pour un parchemin
     * valide ou un lot d'items custom
     */
    public Optional<ContractId> findInvalidContract(AuctionItem item) {
        return switch (item) {
            case ContractScroll(ContractId contractId) when !contractScrollPort.isValid(contractId) -> Optional.of(contractId);
            case ContractScroll _, CustomItemLot _ -> Optional.empty();
        };
    }
}
