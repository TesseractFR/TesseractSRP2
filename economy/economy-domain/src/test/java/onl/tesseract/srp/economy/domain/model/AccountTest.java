package onl.tesseract.srp.economy.domain.model;

import onl.tesseract.srp.common.domain.model.AccountId;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountTest {

    @Test
    void constructor_rejectsNullId() {
        AccountBalance balance = new AccountBalance(BigDecimal.ZERO);

        assertThrows(NullPointerException.class, () -> new Account(null, balance));
    }

    @Test
    void constructor_rejectsNullBalance() {
        AccountId id = new AccountId(UUID.randomUUID());

        assertThrows(NullPointerException.class, () -> new Account(id, null));
    }

    @Test
    void deposit_increasesBalance() {
        Account account = accountWithBalance(100);

        account.deposit(MoneyValue.of(50));

        assertEquals(balanceOf(150), account.getBalance());
    }

    @Test
    void withdraw_decreasesBalance() {
        Account account = accountWithBalance(100);

        account.withdraw(MoneyValue.of(30));

        assertEquals(balanceOf(70), account.getBalance());
    }

    @Test
    void withdraw_canMakeBalanceNegative() {
        Account account = accountWithBalance(100);

        account.withdraw(MoneyValue.of(150));

        assertEquals(balanceOf(-50), account.getBalance());
    }

    private static Account accountWithBalance(long value) {
        return new Account(new AccountId(UUID.randomUUID()), balanceOf(value));
    }

    private static AccountBalance balanceOf(long value) {
        return new AccountBalance(BigDecimal.valueOf(value));
    }
}
