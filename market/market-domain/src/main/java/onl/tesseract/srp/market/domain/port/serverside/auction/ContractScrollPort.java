package onl.tesseract.srp.market.domain.port.serverside.auction;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.domain.model.auction.ContractId;

import java.util.Optional;

/** Port d'accès aux contrats des parchemins vendus à l'hôtel des ventes. */
public interface ContractScrollPort {

    /** @return {@code true} si le contrat du parchemin existe et n'a pas expiré */
    boolean isValid(ContractId contractId);

    /** @return la récompense du contrat, ou {@link Optional#empty()} s'il a expiré ou n'existe plus */
    Optional<MoneyValue> findReward(ContractId contractId);
}
