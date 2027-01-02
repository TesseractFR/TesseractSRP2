package onl.tesseract.srp.player.adapter.serverside.economy;

import onl.tesseract.srp.common.domain.model.AccountId;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.economy.domain.model.AccountBalance;
import onl.tesseract.srp.economy.domain.model.transaction.TransactionReason;
import onl.tesseract.srp.economy.domain.model.transaction.TransactionSubReason;
import onl.tesseract.srp.economy.domain.port.userside.AccountCreationService;
import onl.tesseract.srp.economy.domain.port.userside.AccountTransactionService;
import onl.tesseract.srp.player.domain.model.MoneyMovementReason;
import onl.tesseract.srp.player.domain.model.PlayerRank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EconomyPlayerMoneyRepositoryTest {

    private static final AccountId ACCOUNT = AccountId.generate();
    private static final MoneyValue AMOUNT = MoneyValue.of(500);
    private static final MoneyMovementReason REASON = new MoneyMovementReason("Staff", "Give", "Event");

    private AccountTransactionService accountTransactionService;
    private EconomyPlayerMoneyRepository repository;

    @BeforeEach
    void setUp() {
        accountTransactionService = mock(AccountTransactionService.class);
        repository = new EconomyPlayerMoneyRepository(mock(AccountCreationService.class), accountTransactionService);
    }

    private void balanceIs(String balance) {
        when(accountTransactionService.getBalance(ACCOUNT)).thenReturn(new AccountBalance(new BigDecimal(balance)));
    }

    @Test
    void canPay_returnsTrueWhenBalanceIsExactlyTheAmount() {
        // given
        balanceIs("500.00");

        // when / then
        assertTrue(repository.canPay(ACCOUNT, AMOUNT));
    }

    @Test
    void canPay_returnsFalseWhenBalanceIsJustBelowTheAmount() {
        // given
        balanceIs("499.99");

        // when / then
        assertFalse(repository.canPay(ACCOUNT, AMOUNT));
    }

    @Test
    void credit_forwardsReasonToEconomy() {
        // when
        repository.credit(ACCOUNT, AMOUNT, REASON);

        // then
        verify(accountTransactionService).credit(ACCOUNT, AMOUNT, new TransactionReason("Staff"),
                new TransactionSubReason("Give"), "Event");
    }

    @Test
    void debit_forwardsReasonToEconomy() {
        // when
        repository.debit(ACCOUNT, AMOUNT, REASON);

        // then
        verify(accountTransactionService).debit(ACCOUNT, AMOUNT, new TransactionReason("Staff"),
                new TransactionSubReason("Give"), "Event");
    }

    @Test
    void payRank_debitsRankCostWithRankReason() {
        // when
        repository.payRank(ACCOUNT, PlayerRank.Explorateur);

        // then
        verify(accountTransactionService).debit(ACCOUNT, PlayerRank.Explorateur.getCost(), new TransactionReason("Player"),
                new TransactionSubReason("Rank"), "Explorateur");
    }
}
