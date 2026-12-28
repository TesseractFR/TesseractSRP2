package onl.tesseract.srp.economy.domain.port.userside;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.economy.domain.model.Account;
import onl.tesseract.srp.economy.domain.model.AccountBalance;
import onl.tesseract.srp.economy.domain.model.AccountId;
import onl.tesseract.srp.economy.domain.model.exception.AccountNotFoundException;
import onl.tesseract.srp.economy.domain.model.exception.SameAccountTransferException;
import onl.tesseract.srp.economy.domain.model.transaction.Transaction;
import onl.tesseract.srp.economy.domain.model.transaction.TransactionReason;
import onl.tesseract.srp.economy.domain.model.transaction.TransactionSubReason;
import onl.tesseract.srp.economy.domain.port.serverside.AccountRepository;
import onl.tesseract.srp.economy.domain.port.serverside.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AccountTransactionServiceTest {
    private static final TransactionReason REASON = new TransactionReason("MARKET");
    private static final TransactionSubReason SUB_REASON = new TransactionSubReason("SHOP_TRADE");
    private static final MoneyValue AMOUNT = MoneyValue.of(30);
    private static final String DETAIL = "64 pierres";
    private static final Instant NOW = Instant.parse("2026-12-28T12:00:00Z");

    private final AccountRepository accountRepository = mock(AccountRepository.class);
    private final TransactionRepository transactionRepository = mock(TransactionRepository.class);
    private final AccountTransactionService accountTransactionService =
            new AccountTransactionService(accountRepository, transactionRepository, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void transfer_movesMoneyAndSavesBothAccountsAndTheTransaction() {
        Account source = existingAccount(100);
        Account destination = existingAccount(20);

        accountTransactionService.transfer(source.getId(), destination.getId(), AMOUNT, REASON, SUB_REASON, DETAIL);

        assertEquals(balanceOf(70), source.getBalance());
        assertEquals(balanceOf(50), destination.getBalance());
        verify(accountRepository).saveTransfer(source, destination);
        verify(transactionRepository).save(transaction(source.getId(), destination.getId()));
    }

    @Test
    void transfer_canMakeSourceBalanceNegative() {
        Account source = existingAccount(10);
        Account destination = existingAccount(0);

        accountTransactionService.transfer(source.getId(), destination.getId(), AMOUNT, REASON, SUB_REASON, DETAIL);

        assertEquals(balanceOf(-20), source.getBalance());
        assertEquals(balanceOf(30), destination.getBalance());
    }

    @Test
    void transfer_rejectsSameAccount() {
        AccountId accountId = AccountId.generate();

        assertThrows(SameAccountTransferException.class,
                () -> accountTransactionService.transfer(accountId, accountId, AMOUNT, REASON, SUB_REASON, DETAIL));

        verifyNoInteractions(accountRepository);
    }

    @Test
    void transfer_changesNothingWhenDestinationDoesNotExist() {
        Account source = existingAccount(100);
        AccountId unknownId = AccountId.generate();
        when(accountRepository.getById(unknownId)).thenThrow(new AccountNotFoundException(unknownId));

        assertThrows(AccountNotFoundException.class,
                () -> accountTransactionService.transfer(source.getId(), unknownId, AMOUNT, REASON, SUB_REASON, DETAIL));

        assertEquals(balanceOf(100), source.getBalance());
        verify(accountRepository, never()).save(any());
        verify(accountRepository, never()).saveTransfer(any(), any());
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void credit_addsMoneyAndSavesAccountAndTransactionFromServer() {
        Account account = existingAccount(100);

        accountTransactionService.credit(account.getId(), AMOUNT, REASON, SUB_REASON, DETAIL);

        assertEquals(balanceOf(130), account.getBalance());
        verify(accountRepository).save(account);
        verify(transactionRepository).save(transaction(AccountId.SERVER, account.getId()));
    }

    @Test
    void debit_removesMoneyAndSavesAccountAndTransactionToServer() {
        Account account = existingAccount(100);

        accountTransactionService.debit(account.getId(), AMOUNT, REASON, SUB_REASON, DETAIL);

        assertEquals(balanceOf(70), account.getBalance());
        verify(accountRepository).save(account);
        verify(transactionRepository).save(transaction(account.getId(), AccountId.SERVER));
    }

    @Test
    void getBalance_returnsAccountBalance() {
        Account account = existingAccount(100);

        assertEquals(balanceOf(100), accountTransactionService.getBalance(account.getId()));
    }

    @Test
    void transfer_savesMoneyThenHistory() {
        Account source = existingAccount(100);
        Account destination = existingAccount(20);

        accountTransactionService.transfer(source.getId(), destination.getId(), AMOUNT, REASON, SUB_REASON, DETAIL);

        InOrder inOrder = inOrder(accountRepository, transactionRepository);
        inOrder.verify(accountRepository).saveTransfer(source, destination);
        inOrder.verify(transactionRepository).save(transaction(source.getId(), destination.getId()));
    }

    @Test
    void transfer_doesNotWriteHistoryWhenMoneyCannotBeSaved() {
        Account source = existingAccount(100);
        Account destination = existingAccount(20);
        doThrow(new IllegalStateException("Base indisponible")).when(accountRepository).saveTransfer(source, destination);

        assertThrows(IllegalStateException.class, () -> accountTransactionService
                .transfer(source.getId(), destination.getId(), AMOUNT, REASON, SUB_REASON, DETAIL));

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void credit_doesNotWriteHistoryWhenMoneyCannotBeSaved() {
        Account account = existingAccount(100);
        when(accountRepository.save(account)).thenThrow(new IllegalStateException("Base indisponible"));

        assertThrows(IllegalStateException.class,
                () -> accountTransactionService.credit(account.getId(), AMOUNT, REASON, SUB_REASON, DETAIL));

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void debit_doesNotWriteHistoryWhenMoneyCannotBeSaved() {
        Account account = existingAccount(100);
        when(accountRepository.save(account)).thenThrow(new IllegalStateException("Base indisponible"));

        assertThrows(IllegalStateException.class,
                () -> accountTransactionService.debit(account.getId(), AMOUNT, REASON, SUB_REASON, DETAIL));

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void transfer_keepsMoneyMovedWhenHistoryCannotBeSaved() {
        Account source = existingAccount(100);
        Account destination = existingAccount(20);
        doThrow(new IllegalStateException("Base indisponible")).when(transactionRepository).save(any());

        assertThrows(IllegalStateException.class, () -> accountTransactionService
                .transfer(source.getId(), destination.getId(), AMOUNT, REASON, SUB_REASON, DETAIL));

        assertEquals(balanceOf(70), source.getBalance());
        assertEquals(balanceOf(50), destination.getBalance());
        verify(accountRepository).saveTransfer(source, destination);
    }

    @Test
    void transfer_changesNothingWhenTransactionCannotBeCreated() {
        Account source = existingAccount(100);
        Account destination = existingAccount(20);

        assertThrows(IllegalStateException.class, () -> serviceWithBrokenClock()
                .transfer(source.getId(), destination.getId(), AMOUNT, REASON, SUB_REASON, DETAIL));

        assertEquals(balanceOf(100), source.getBalance());
        assertEquals(balanceOf(20), destination.getBalance());
        verify(accountRepository, never()).save(any());
        verify(accountRepository, never()).saveTransfer(any(), any());
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void credit_changesNothingWhenTransactionCannotBeCreated() {
        Account account = existingAccount(100);

        assertThrows(IllegalStateException.class,
                () -> serviceWithBrokenClock().credit(account.getId(), AMOUNT, REASON, SUB_REASON, DETAIL));

        assertEquals(balanceOf(100), account.getBalance());
        verify(accountRepository, never()).save(any());
        verify(accountRepository, never()).saveTransfer(any(), any());
        verifyNoInteractions(transactionRepository);
    }

    @Test
    void debit_changesNothingWhenTransactionCannotBeCreated() {
        Account account = existingAccount(100);

        assertThrows(IllegalStateException.class,
                () -> serviceWithBrokenClock().debit(account.getId(), AMOUNT, REASON, SUB_REASON, DETAIL));

        assertEquals(balanceOf(100), account.getBalance());
        verify(accountRepository, never()).save(any());
        verify(accountRepository, never()).saveTransfer(any(), any());
        verifyNoInteractions(transactionRepository);
    }

    /** Service qui ne peut créer aucune transaction : l'heure est illisible. */
    private AccountTransactionService serviceWithBrokenClock() {
        Clock brokenClock = mock(Clock.class);
        when(brokenClock.instant()).thenThrow(new IllegalStateException("Heure illisible"));
        return new AccountTransactionService(accountRepository, transactionRepository, brokenClock);
    }

    private static Transaction transaction(AccountId source, AccountId destination) {
        return new Transaction(source, destination, AMOUNT, REASON, SUB_REASON, DETAIL, NOW);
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
