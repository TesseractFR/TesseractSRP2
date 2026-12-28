package onl.tesseract.srp.economy.adapter.serverside.jpa;

import onl.tesseract.srp.economy.adapter.serverside.jpa.entity.AccountEntity;
import onl.tesseract.srp.economy.domain.model.Account;
import onl.tesseract.srp.economy.domain.model.AccountBalance;
import onl.tesseract.srp.economy.domain.model.AccountId;
import org.springframework.stereotype.Component;

/** Convertit les comptes entre le domaine et la table {@code t_economy_account}. */
@Component
public class AccountMapper {

    public AccountEntity toEntity(Account account) {
        AccountEntity entity = new AccountEntity();
        entity.setId(account.getId().value());
        entity.setBalance(account.getBalance().value());
        return entity;
    }

    public Account toDomain(AccountEntity entity) {
        return new Account(new AccountId(entity.getId()), new AccountBalance(entity.getBalance()));
    }
}
