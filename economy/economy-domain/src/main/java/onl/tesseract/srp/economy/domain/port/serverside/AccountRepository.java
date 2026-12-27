package onl.tesseract.srp.economy.domain.port.serverside;

import onl.tesseract.srp.common.domain.port.serverside.Repository;
import onl.tesseract.srp.economy.domain.model.Account;
import onl.tesseract.srp.economy.domain.model.AccountId;

/** Port de persistance des comptes. */
public interface AccountRepository extends Repository<Account, AccountId> {
}
