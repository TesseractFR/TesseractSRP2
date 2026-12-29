package onl.tesseract.srp.player.domain.port.userside;

import onl.tesseract.srp.common.domain.model.AccountId;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.player.domain.model.PlayerRank;
import onl.tesseract.srp.player.domain.model.SrpPlayer;
import onl.tesseract.srp.player.domain.model.event.PlayerRankChangedEvent;
import onl.tesseract.srp.player.domain.port.serverside.PlayerMoneyRepository;
import onl.tesseract.srp.player.domain.port.serverside.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PlayerRankServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final AccountId ACCOUNT = new AccountId(UUID.fromString("00000000-0000-0000-0000-000000000002"));

    private PlayerRepository repository;
    private PlayerMoneyRepository playerMoneyRepository;
    private EventPublisher eventPublisher;
    private PlayerRankService service;

    @BeforeEach
    void setUp() {
        repository = mock(PlayerRepository.class);
        playerMoneyRepository = mock(PlayerMoneyRepository.class);
        eventPublisher = mock(EventPublisher.class);
        service = new PlayerRankService(
                new SrpPlayerProfileService(repository, playerMoneyRepository), playerMoneyRepository, eventPublisher);
    }

    private SrpPlayer storedPlayer(PlayerRank rank) {
        SrpPlayer player = new SrpPlayer(PLAYER, rank, ACCOUNT, rank.getTitle().getId(), 0);
        when(repository.findById(PLAYER)).thenReturn(Optional.of(player));
        return player;
    }

    private void playerCanPay(PlayerRank rank, boolean canPay) {
        when(playerMoneyRepository.canPay(ACCOUNT, rank.getCost())).thenReturn(canPay);
    }

    private PlayerRankChangedEvent publishedEvent() {
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher).publish(captor.capture());
        return (PlayerRankChangedEvent) captor.getValue();
    }

    @Test
    void changeRank_updatesRankAndTitleAndSaves() {
        // given
        SrpPlayer player = storedPlayer(PlayerRank.Survivant);

        // when
        boolean changed = service.changeRank(PLAYER, PlayerRank.Baron);

        // then
        assertTrue(changed);
        assertEquals(PlayerRank.Baron, player.getRank());
        assertEquals(PlayerRank.Baron.getTitle().getId(), player.getTitleID());
        verify(repository).save(player);
    }

    @Test
    void changeRank_publishesRankChangedEventWithNewRank() {
        // given
        storedPlayer(PlayerRank.Survivant);

        // when
        service.changeRank(PLAYER, PlayerRank.Baron);

        // then
        PlayerRankChangedEvent event = publishedEvent();
        assertEquals(PLAYER.value(), event.getPlayerId());
        assertEquals(PlayerRank.Baron, event.getNewRank());
        verifyNoInteractions(playerMoneyRepository);
    }

    @Test
    void changeRank_returnsFalseWithoutSavingNorPublishingWhenRankIsAlreadySet() {
        // given
        storedPlayer(PlayerRank.Baron);

        // when
        boolean changed = service.changeRank(PLAYER, PlayerRank.Baron);

        // then
        assertFalse(changed);
        verify(repository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void buyNextRank_updatesRankAndTitleAndSaves() {
        // given
        SrpPlayer player = storedPlayer(PlayerRank.Survivant);
        playerCanPay(PlayerRank.Explorateur, true);

        // when
        boolean bought = service.buyNextRank(PLAYER);

        // then
        assertTrue(bought);
        assertEquals(PlayerRank.Explorateur, player.getRank());
        assertEquals(PlayerRank.Explorateur.getTitle().getId(), player.getTitleID());
        verify(repository).save(player);
    }

    @Test
    void buyNextRank_paysPurchasedRankFromPlayerAccount() {
        // given
        storedPlayer(PlayerRank.Survivant);
        playerCanPay(PlayerRank.Explorateur, true);

        // when
        service.buyNextRank(PLAYER);

        // then
        verify(playerMoneyRepository).payRank(ACCOUNT, PlayerRank.Explorateur);
    }

    @Test
    void buyNextRank_paysBeforeSavingPlayer() {
        // given
        SrpPlayer player = storedPlayer(PlayerRank.Survivant);
        playerCanPay(PlayerRank.Explorateur, true);

        // when
        service.buyNextRank(PLAYER);

        // then
        InOrder inOrder = inOrder(playerMoneyRepository, repository);
        inOrder.verify(playerMoneyRepository).payRank(ACCOUNT, PlayerRank.Explorateur);
        inOrder.verify(repository).save(player);
    }

    @Test
    void buyNextRank_changesNothingWhenPaymentFails() {
        // given
        SrpPlayer player = storedPlayer(PlayerRank.Survivant);
        playerCanPay(PlayerRank.Explorateur, true);
        doThrow(new IllegalStateException()).when(playerMoneyRepository).payRank(ACCOUNT, PlayerRank.Explorateur);

        // when / then
        assertThrows(IllegalStateException.class, () -> service.buyNextRank(PLAYER));
        assertEquals(PlayerRank.Survivant, player.getRank());
        assertEquals(PlayerRank.Survivant.getTitle().getId(), player.getTitleID());
        verify(repository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void buyNextRank_publishesRankChangedEventWithPurchasedRank() {
        // given
        storedPlayer(PlayerRank.Survivant);
        playerCanPay(PlayerRank.Explorateur, true);

        // when
        service.buyNextRank(PLAYER);

        // then
        PlayerRankChangedEvent event = publishedEvent();
        assertEquals(PLAYER.value(), event.getPlayerId());
        assertEquals(PlayerRank.Explorateur, event.getNewRank());
    }

    @Test
    void buyNextRank_returnsFalseWithoutSavingWhenPlayerHasNotEnoughMoney() {
        // given
        SrpPlayer player = storedPlayer(PlayerRank.Survivant);
        playerCanPay(PlayerRank.Explorateur, false);

        // when
        boolean bought = service.buyNextRank(PLAYER);

        // then
        assertFalse(bought);
        assertEquals(PlayerRank.Survivant, player.getRank());
        verify(repository, never()).save(any());
        verify(playerMoneyRepository, never()).payRank(any(), any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void buyNextRank_returnsFalseWithoutSavingWhenPlayerHasLastRank() {
        // given
        storedPlayer(PlayerRank.Empereur);

        // when
        boolean bought = service.buyNextRank(PLAYER);

        // then
        assertFalse(bought);
        verify(repository, never()).save(any());
        verifyNoInteractions(playerMoneyRepository, eventPublisher);
    }
}
