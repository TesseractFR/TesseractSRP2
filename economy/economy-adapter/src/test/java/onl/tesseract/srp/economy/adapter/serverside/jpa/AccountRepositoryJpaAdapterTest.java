package onl.tesseract.srp.economy.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.economy.adapter.serverside.jpa.entity.AccountEntity;
import onl.tesseract.srp.economy.adapter.serverside.jpa.repository.AccountJpaRepository;
import onl.tesseract.srp.economy.domain.model.Account;
import onl.tesseract.srp.economy.domain.model.AccountBalance;
import onl.tesseract.srp.economy.domain.model.AccountId;
import onl.tesseract.srp.economy.domain.model.exception.AccountNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AccountRepositoryJpaAdapterTest {
    private static final MoneyValue AMOUNT = MoneyValue.of(30);

    private final AccountMapper accountMapper = new AccountMapper();
    private final AccountJpaRepository accountJpaRepository = mock(AccountJpaRepository.class);
    private final RecordingTransactionManager transactionManager = new RecordingTransactionManager();
    private final AccountRepositoryJpaAdapter accountRepository =
            new AccountRepositoryJpaAdapter(accountJpaRepository, accountMapper, transactionManager);

    @Test
    void getById_throwsWhenAccountDoesNotExist() {
        AccountId unknownId = AccountId.generate();

        assertThrows(AccountNotFoundException.class, () -> accountRepository.getById(unknownId));
    }

    @Test
    void save_keepsAccountInCache() {
        Account account = accountWithBalance(100);

        accountRepository.save(account);

        assertSame(account, accountRepository.getById(account.getId()));
        verify(accountJpaRepository).save(accountMapper.toEntity(account));
    }

    @Test
    void save_failureMakesNextReadComeFromDatabase() {
        Account account = accountReadFromDatabase(100);
        IllegalStateException failure = new IllegalStateException("Base indisponible");
        doThrow(failure).when(accountJpaRepository).save(any());
        account.deposit(AMOUNT);

        assertSame(failure, assertThrows(IllegalStateException.class, () -> accountRepository.save(account)));

        assertDatabaseBalance(100, account);
    }

    @Test
    void saveTransfer_savesBothAccountsInOneCommittedTransaction() {
        Account source = accountReadFromDatabase(100);
        Account destination = accountReadFromDatabase(20);
        List<Boolean> transactionActiveAtSave = new ArrayList<>();
        doAnswer(invocation -> {
            transactionActiveAtSave.add(TransactionSynchronizationManager.isActualTransactionActive());
            return invocation.getArgument(0);
        }).when(accountJpaRepository).save(any());
        source.withdraw(AMOUNT);
        destination.deposit(AMOUNT);

        accountRepository.saveTransfer(source, destination);

        verify(accountJpaRepository).save(accountMapper.toEntity(source));
        verify(accountJpaRepository).save(accountMapper.toEntity(destination));
        assertEquals(List.of(true, true), transactionActiveAtSave);
        assertEquals(List.of("begin", "commit"), transactionManager.steps);
        assertSame(source, accountRepository.getById(source.getId()));
        assertSame(destination, accountRepository.getById(destination.getId()));
    }

    @Test
    void saveTransfer_rollsBackAndReadsDatabaseAgainWhenSecondSaveFails() {
        Account source = accountReadFromDatabase(100);
        Account destination = accountReadFromDatabase(20);
        source.withdraw(AMOUNT);
        destination.deposit(AMOUNT);
        IllegalStateException failure = new IllegalStateException("Base indisponible");
        doThrow(failure).when(accountJpaRepository).save(accountMapper.toEntity(destination));

        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> accountRepository.saveTransfer(source, destination)));

        assertEquals(List.of("begin", "rollback"), transactionManager.steps);
        assertDatabaseBalance(100, source);
        assertDatabaseBalance(20, destination);
    }

    @Test
    void saveTransfer_readsDatabaseAgainWhenTransactionCannotOpen() {
        Account source = accountReadFromDatabase(100);
        Account destination = accountReadFromDatabase(20);
        source.withdraw(AMOUNT);
        destination.deposit(AMOUNT);
        transactionManager.beginFails = true;

        assertThrows(CannotCreateTransactionException.class, () -> accountRepository.saveTransfer(source, destination));

        assertDatabaseBalance(100, source);
        assertDatabaseBalance(20, destination);
    }

    @Test
    void saveTransfer_readsDatabaseAgainWhenCommitFails() {
        Account source = accountReadFromDatabase(100);
        Account destination = accountReadFromDatabase(20);
        source.withdraw(AMOUNT);
        destination.deposit(AMOUNT);
        transactionManager.commitFails = true;

        assertThrows(TransactionSystemException.class, () -> accountRepository.saveTransfer(source, destination));

        assertDatabaseBalance(100, source);
        assertDatabaseBalance(20, destination);
    }

    private void assertDatabaseBalance(long expectedBalance, Account account) {
        assertEquals(balanceOf(expectedBalance), accountRepository.getById(account.getId()).getBalance());
    }

    /** Compte présent en base, et déjà lu : il est donc dans le cache. */
    private Account accountReadFromDatabase(long balance) {
        AccountEntity entity = accountMapper.toEntity(accountWithBalance(balance));
        when(accountJpaRepository.findById(entity.getId())).thenReturn(Optional.of(entity));
        Account account = accountRepository.getById(new AccountId(entity.getId()));
        assertSame(account, accountRepository.getById(account.getId()), "Le compte doit être en cache");
        return account;
    }

    private static Account accountWithBalance(long balance) {
        return new Account(AccountId.generate(), balanceOf(balance));
    }

    private static AccountBalance balanceOf(long value) {
        return new AccountBalance(BigDecimal.valueOf(value));
    }

    /** Gère de vraies transactions Spring sans base, et note leurs étapes. */
    private static final class RecordingTransactionManager extends AbstractPlatformTransactionManager {
        private final List<String> steps = new ArrayList<>();
        private boolean beginFails;
        private boolean commitFails;

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
            if (beginFails) {
                throw new CannotCreateTransactionException("Base indisponible");
            }
            steps.add("begin");
        }

        @Override
        protected void doCommit(DefaultTransactionStatus status) {
            if (commitFails) {
                throw new TransactionSystemException("Validation impossible");
            }
            steps.add("commit");
        }

        @Override
        protected void doRollback(DefaultTransactionStatus status) {
            steps.add("rollback");
        }
    }
}
