package onl.tesseract.srp.economy.domain.port.userside;

import onl.tesseract.srp.economy.domain.model.Account;
import onl.tesseract.srp.economy.domain.model.AccountBalance;
import onl.tesseract.srp.economy.domain.model.AccountId;
import onl.tesseract.srp.economy.domain.port.serverside.AccountRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AccountCreationServiceTest {
    private final AccountRepository accountRepository = mock(AccountRepository.class);
    private final AccountCreationService accountCreationService = new AccountCreationService(accountRepository);

    @Test
    void createAccount_savesEmptyAccountAndReturnsItsId() {
        AccountId accountId = accountCreationService.createAccount();

        ArgumentCaptor<Account> savedAccount = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(savedAccount.capture());
        assertEquals(accountId, savedAccount.getValue().getId());
        assertEquals(AccountBalance.zero(), savedAccount.getValue().getBalance());
    }

    @Test
    void createAccount_returnsDifferentIdEachTime() {
        assertNotEquals(accountCreationService.createAccount(), accountCreationService.createAccount());
    }
}
