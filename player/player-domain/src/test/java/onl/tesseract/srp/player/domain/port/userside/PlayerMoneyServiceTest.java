package onl.tesseract.srp.player.domain.port.userside;

import onl.tesseract.srp.common.domain.model.AccountId;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.domain.model.MoneyMovementReason;
import onl.tesseract.srp.player.domain.model.SrpPlayer;
import onl.tesseract.srp.player.domain.port.serverside.PlayerMoneyRepository;
import onl.tesseract.srp.player.domain.port.serverside.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PlayerMoneyServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final AccountId ACCOUNT = new AccountId(UUID.fromString("00000000-0000-0000-0000-000000000002"));
    private static final MoneyValue AMOUNT = MoneyValue.of(40);
    private static final MoneyMovementReason REASON = new MoneyMovementReason("Job", "Salary", "Miner");

    private PlayerMoneyRepository playerMoneyRepository;
    private PlayerMoneyService service;

    @BeforeEach
    void setUp() {
        PlayerRepository playerRepository = mock(PlayerRepository.class);
        playerMoneyRepository = mock(PlayerMoneyRepository.class);
        when(playerRepository.findById(PLAYER)).thenReturn(Optional.of(new SrpPlayer(PLAYER, ACCOUNT)));
        service = new PlayerMoneyService(
                new SrpPlayerProfileService(playerRepository, playerMoneyRepository), playerMoneyRepository);
    }

    @Test
    void getBalance_returnsBalanceOfPlayerAccount() {
        // given
        when(playerMoneyRepository.getBalance(ACCOUNT)).thenReturn(MoneyValue.of(100));

        // when
        MoneyValue balance = service.getBalance(PLAYER);

        // then
        assertEquals(MoneyValue.of(100), balance);
    }

    @Test
    void addMoney_creditsPlayerAccountWithReason() {
        // when
        service.addMoney(PLAYER, AMOUNT, REASON);

        // then
        verify(playerMoneyRepository).credit(ACCOUNT, AMOUNT, REASON);
    }

    @Test
    void removeMoney_debitsPlayerAccountWithReasonWhenMoneyIsEnough() {
        // given
        when(playerMoneyRepository.canPay(ACCOUNT, AMOUNT)).thenReturn(true);

        // when
        boolean removed = service.removeMoney(PLAYER, AMOUNT, REASON);

        // then
        assertTrue(removed);
        verify(playerMoneyRepository).debit(ACCOUNT, AMOUNT, REASON);
    }

    @Test
    void removeMoney_returnsFalseWithoutDebitingWhenMoneyIsNotEnough() {
        // given
        when(playerMoneyRepository.canPay(ACCOUNT, AMOUNT)).thenReturn(false);

        // when
        boolean removed = service.removeMoney(PLAYER, AMOUNT, REASON);

        // then
        assertFalse(removed);
        verify(playerMoneyRepository, never()).debit(any(), any(), any());
    }

    @Test
    void addMoneyAsStaff_creditsPlayerAccountWithStaffReason() {
        // when
        service.addMoneyAsStaff(PLAYER, AMOUNT);

        // then
        verify(playerMoneyRepository).credit(ACCOUNT, AMOUNT, new MoneyMovementReason("Staff", "Give", ""));
    }

    @Test
    void removeMoneyAsStaff_debitsPlayerAccountWithStaffReasonWhenMoneyIsEnough() {
        // given
        when(playerMoneyRepository.canPay(ACCOUNT, AMOUNT)).thenReturn(true);

        // when
        boolean removed = service.removeMoneyAsStaff(PLAYER, AMOUNT);

        // then
        assertTrue(removed);
        verify(playerMoneyRepository).debit(ACCOUNT, AMOUNT, new MoneyMovementReason("Staff", "Take", ""));
    }

    @Test
    void removeMoneyAsStaff_returnsFalseWithoutDebitingWhenMoneyIsNotEnough() {
        // given
        when(playerMoneyRepository.canPay(ACCOUNT, AMOUNT)).thenReturn(false);

        // when
        boolean removed = service.removeMoneyAsStaff(PLAYER, AMOUNT);

        // then
        assertFalse(removed);
        verify(playerMoneyRepository, never()).debit(any(), any(), any());
    }
}
