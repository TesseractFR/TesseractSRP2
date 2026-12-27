package onl.tesseract.srp.economy.domain.port.serverside;

import onl.tesseract.srp.common.domain.port.serverside.Repository;
import onl.tesseract.srp.economy.domain.model.Account;
import onl.tesseract.srp.economy.domain.model.AccountId;
import onl.tesseract.srp.economy.domain.model.exception.AccountNotFoundException;

/** Port de persistance des comptes. {@link #getById} lève {@link AccountNotFoundException} si le compte n'existe pas. */
public interface AccountRepository extends Repository<Account, AccountId> {

    /** Enregistre les deux comptes en une seule opération : si l'un échoue, aucun n'est enregistré. */
    void saveTransfer(Account source, Account destination);
}
