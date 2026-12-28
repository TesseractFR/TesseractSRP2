package onl.tesseract.srp.economy.adapter.serverside.jpa;

import onl.tesseract.srp.economy.domain.model.Account;
import onl.tesseract.srp.economy.domain.model.AccountBalance;
import onl.tesseract.srp.economy.domain.model.AccountId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountMapperTest {
    private final AccountMapper accountMapper = new AccountMapper();

    @Test
    void toDomain_restoresAccountWithNegativeBalance() {
        Account account = new Account(AccountId.generate(), new AccountBalance(new BigDecimal("-12.50")));

        Account restoredAccount = accountMapper.toDomain(accountMapper.toEntity(account));

        assertEquals(account.getId(), restoredAccount.getId());
        assertEquals(account.getBalance(), restoredAccount.getBalance());
    }
}
