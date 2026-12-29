package onl.tesseract.srp.player.domain.port.userside;

import onl.tesseract.srp.common.domain.model.AccountId;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.domain.model.SrpPlayer;
import onl.tesseract.srp.player.domain.model.PlayerRank;
import onl.tesseract.srp.player.domain.port.serverside.PlayerMoneyRepository;
import onl.tesseract.srp.player.domain.port.serverside.PlayerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SrpPlayerProfileServiceTest {

    private static final PlayerId PLAYER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final AccountId ACCOUNT = new AccountId(UUID.fromString("00000000-0000-0000-0000-000000000002"));

    private PlayerRepository repository;
    private PlayerMoneyRepository playerMoneyRepository;
    private SrpPlayerProfileService service;

    @BeforeEach
    void setUp() {
        repository = mock(PlayerRepository.class);
        playerMoneyRepository = mock(PlayerMoneyRepository.class);
        service = new SrpPlayerProfileService(repository, playerMoneyRepository);
    }

    @Test
    void getPlayer_returnsStoredPlayer() {
        // given
        SrpPlayer stored = new SrpPlayer(PLAYER, PlayerRank.Noble, ACCOUNT, "Noble", 3);
        when(repository.findById(PLAYER)).thenReturn(Optional.of(stored));

        // when
        SrpPlayer player = service.getPlayer(PLAYER);

        // then
        assertSame(stored, player);
        verify(playerMoneyRepository, never()).initAccount();
        verify(repository, never()).save(any());
    }

    @Test
    void getPlayer_createsAndSavesDefaultPlayerWithNewAccountWhenNothingIsStored() {
        // given
        when(repository.findById(PLAYER)).thenReturn(Optional.empty());
        when(playerMoneyRepository.initAccount()).thenReturn(ACCOUNT);

        // when
        SrpPlayer player = service.getPlayer(PLAYER);

        // then
        assertEquals(PLAYER, player.getUniqueId());
        assertEquals(PlayerRank.Survivant, player.getRank());
        assertEquals(PlayerRank.Survivant.getTitle().getId(), player.getTitleID());
        assertEquals(ACCOUNT, player.getAccountId());
        assertEquals(0, player.getIlluminationPoints());
        verify(repository).save(player);
    }

    @Test
    void savePlayer_delegatesToRepository() {
        // given
        SrpPlayer player = new SrpPlayer(PLAYER, ACCOUNT);

        // when
        service.savePlayer(player);

        // then
        verify(repository).save(player);
    }
}
