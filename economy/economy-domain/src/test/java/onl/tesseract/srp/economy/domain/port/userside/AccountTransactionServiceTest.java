package onl.tesseract.srp.economy.domain.port.userside;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.economy.domain.model.Account;
import onl.tesseract.srp.economy.domain.model.AccountBalance;
import onl.tesseract.srp.economy.domain.model.AccountId;
import onl.tesseract.srp.economy.domain.model.exception.AccountNotFoundException;
import onl.tesseract.srp.economy.domain.model.exception.SameAccountTransferException;
import onl.tesseract.srp.economy.domain.port.serverside.AccountRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AccountTransactionServiceTest {
    private final AccountRepository accountRepository = mock(AccountRepository.class);
    private final AccountTransactionService accountTransactionService = new AccountTransactionService(accountRepository);

    @Test
    void transfer_movesMoneyAndSavesBothAccountsTogether() {
        Account source = existingAccount(100);
        Account destination = existingAccount(20);

        accountTransactionService.transfer(source.getId(), destination.getId(), MoneyValue.of(30));

        assertEquals(balanceOf(70), source.getBalance());
        assertEquals(balanceOf(50), destination.getBalance());
        verify(accountRepository).saveTransfer(source, destination);
        verify(accountRepository, never()).save(any());
    }

    @Test
    void transfer_canMakeSourceBalanceNegative() {
        Account source = existingAccount(10);
        Account destination = existingAccount(0);

        accountTransactionService.transfer(source.getId(), destination.getId(), MoneyValue.of(30));

        assertEquals(balanceOf(-20), source.getBalance());
        assertEquals(balanceOf(30), destination.getBalance());
    }

    @Test
    void transfer_rejectsSameAccount() {
        AccountId accountId = AccountId.generate();
        MoneyValue amount = MoneyValue.of(30);

        assertThrows(SameAccountTransferException.class,
                () -> accountTransactionService.transfer(accountId, accountId, amount));

        verifyNoInteractions(accountRepository);
    }

    @Test
    void transfer_changesNothingWhenDestinationDoesNotExist() {
        Account source = existingAccount(100);
        AccountId unknownId = AccountId.generate();
        MoneyValue amount = MoneyValue.of(30);
        when(accountRepository.getById(unknownId)).thenThrow(new AccountNotFoundException(unknownId));

        assertThrows(AccountNotFoundException.class,
                () -> accountTransactionService.transfer(source.getId(), unknownId, amount));

        assertEquals(balanceOf(100), source.getBalance());
        verify(accountRepository, never()).saveTransfer(any(), any());
    }

    @Test
    void credit_addsMoneyAndSavesAccount() {
        Account account = existingAccount(100);

        accountTransactionService.credit(account.getId(), MoneyValue.of(30));

        assertEquals(balanceOf(130), account.getBalance());
        verify(accountRepository).save(account);
    }

    @Test
    void debit_removesMoneyAndSavesAccount() {
        Account account = existingAccount(100);

        accountTransactionService.debit(account.getId(), MoneyValue.of(30));

        assertEquals(balanceOf(70), account.getBalance());
        verify(accountRepository).save(account);
    }

    @Test
    void getBalance_returnsAccountBalance() {
        Account account = existingAccount(100);

        assertEquals(balanceOf(100), accountTransactionService.getBalance(account.getId()));
    }

    private Account existingAccount(long balance) {
        Account account = new Account(AccountId.generate(), balanceOf(balance));
        when(accountRepository.getById(account.getId())).thenReturn(account);
        return account;
    }

    private static AccountBalance balanceOf(long value) {
        return new AccountBalance(BigDecimal.valueOf(value));
    }
}
