package onl.tesseract.srp.territory.domain.port.userside.guild;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.territory.domain.model.enums.result.ClaimResult;
import onl.tesseract.srp.territory.domain.model.enums.result.UnclaimResult;
import onl.tesseract.srp.territory.domain.model.guild.Guild;
import onl.tesseract.srp.territory.domain.model.guild.GuildChunk;
import onl.tesseract.srp.territory.domain.model.guild.event.GuildLevelUpEvent;
import onl.tesseract.srp.territory.domain.port.serverside.GuildRepository;
import onl.tesseract.srp.territory.domain.port.serverside.PlayerGuildMessagingRepository;
import onl.tesseract.srp.territory.domain.port.serverside.SrpPlayerRepository;
import onl.tesseract.srp.territory.domain.port.serverside.TerritoryChunkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GuildServiceTest {
    private static final UUID LEADER_ID = UUID.randomUUID();
    private static final String GUILD_WORLD = "novaterra";
    private static final int GUILD_COST = 10_000;

    private GuildRepository guildRepository;
    private TerritoryChunkRepository territoryChunkRepository;
    private SrpPlayerRepository playerRepository;
    private MoneyService moneyService;
    private EventPublisher eventPublisher;
    private GuildService guildService;
    private Guild guild;

    @BeforeEach
    void setUp() {
        guildRepository = mock(GuildRepository.class);
        territoryChunkRepository = mock(TerritoryChunkRepository.class);
        playerRepository = mock(SrpPlayerRepository.class);
        moneyService = mock(MoneyService.class);
        eventPublisher = mock(EventPublisher.class);
        guildService = new GuildService(guildRepository, territoryChunkRepository, playerRepository,
                eventPublisher, moneyService, mock(PlayerGuildMessagingRepository.class));
        guild = new Guild(LEADER_ID, "Guilde", new Coordinate(0, 0, 0, new ChunkCoord(0, 0, GUILD_WORLD)));
        when(guildRepository.findById(guild.getId())).thenReturn(Optional.of(guild));
        when(guildRepository.getById(guild.getId())).thenReturn(guild);
    }

    @Test
    void payFromBank_debitsBankWhenItHasEnoughMoney() {
        guild.addMoney(100);

        boolean isPaid = guildService.payFromBank(guild.getId(), 60);

        assertTrue(isPaid);
        assertEquals(40, guild.getMoney());
        verify(guildRepository).save(guild);
    }

    @Test
    void payFromBank_returnsFalseWithoutDebitWhenBankHasNotEnoughMoney() {
        guild.addMoney(50);

        boolean isPaid = guildService.payFromBank(guild.getId(), 60);

        assertFalse(isPaid);
        assertEquals(50, guild.getMoney());
        verify(guildRepository, never()).save(guild);
    }

    @Test
    void depositToBank_creditsBank() {
        guildService.depositToBank(guild.getId(), 10);

        assertEquals(10, guild.getMoney());
        assertEquals(0, guild.getXp());
        verify(guildRepository).save(guild);
    }

    @Test
    void addXp_addsXpWithoutLevelUpBelowThreshold() {
        guildService.addXp(guild.getId(), 500);

        assertEquals(500, guild.getXp());
        assertEquals(1, guild.getLevel());
        assertEquals(0, guild.getMoney());
        verify(guildRepository).save(guild);
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    void addXp_publishesEachLevelUpWhenXpCrossesSeveralLevels() {
        // Le niveau 1 demande 1000 XP et le niveau 2 en demande 2000 : 3000 XP mènent au niveau 3.
        guildService.addXp(guild.getId(), 3000);

        assertEquals(3, guild.getLevel());
        assertEquals(0, guild.getXp());
        ArgumentCaptor<Object> publishedEvents = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher, times(2)).publish(publishedEvents.capture());
        assertEquals(List.of(2, 3), publishedEvents.getAllValues().stream()
                .map(event -> ((GuildLevelUpEvent) event).level())
                .toList());
    }

    @Test
    void getGuildMoney_returnsBankBalance() {
        guild.addMoney(250);

        assertEquals(250, guildService.getGuildMoney(guild.getId()));
    }

    @Test
    void getMemberIds_returnsIdsOfAllMembers() {
        assertEquals(List.of(LEADER_ID), guildService.getMemberIds(guild.getId()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"novaterra", "infera", "oblivia"})
    void createGuild_savesGuildAndItsNineInitialChunks(String guildWorld) {
        UUID founderId = UUID.randomUUID();
        allowGuildCreation(founderId);

        guildService.createGuild(founderId, new Coordinate(0, 64, 0, new ChunkCoord(0, 0, guildWorld)), "Bastion");

        verify(guildRepository).save(any());
        verify(territoryChunkRepository, times(9)).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"elysea", "aeris", "anterra"})
    void createGuild_savesNothingOutsideGuildWorlds(String otherWorld) {
        UUID founderId = UUID.randomUUID();
        allowGuildCreation(founderId);

        guildService.createGuild(founderId, new Coordinate(0, 64, 0, new ChunkCoord(0, 0, otherWorld)), "Bastion");

        verify(guildRepository, never()).save(any());
        verify(moneyService, never()).payCreation(any(), anyInt());
    }

    @Test
    void createGuild_savesNothingWhenPaymentFails() {
        UUID founderId = UUID.randomUUID();
        allowGuildCreation(founderId);
        when(moneyService.payCreation(founderId, GUILD_COST)).thenReturn(false);

        guildService.createGuild(founderId, new Coordinate(0, 64, 0, new ChunkCoord(0, 0, GUILD_WORLD)), "Bastion");

        verify(guildRepository, never()).save(any());
        verify(territoryChunkRepository, never()).save(any());
    }

    @Test
    void createGuild_refundsCreationWhenSavingChunksFails() {
        UUID founderId = UUID.randomUUID();
        allowGuildCreation(founderId);
        doThrow(new IllegalStateException("Base indisponible")).when(territoryChunkRepository).save(any());

        assertThrows(IllegalStateException.class, () -> guildService.createGuild(founderId,
                new Coordinate(0, 64, 0, new ChunkCoord(0, 0, GUILD_WORLD)), "Bastion"));

        verify(moneyService).transfertFromGuild(founderId, GUILD_COST);
    }

    @Test
    void claimChunk_savesOnlyClaimedChunk() {
        Guild claimingGuild = createGuildWithInitialChunks();
        ChunkCoord claimedChunk = new ChunkCoord(2, 0, GUILD_WORLD);

        ClaimResult result = guildService.claimChunk(LEADER_ID, claimedChunk);

        assertEquals(ClaimResult.SUCCESS, result);
        verify(territoryChunkRepository).save(new GuildChunk(claimedChunk, claimingGuild));
        verify(guildRepository, never()).save(any());
    }

    @Test
    void claimChunk_savesNothingWhenChunkBelongsToAnotherGuild() {
        createGuildWithInitialChunks();
        ChunkCoord claimedChunk = new ChunkCoord(2, 0, GUILD_WORLD);
        Guild otherGuild = new Guild(UUID.randomUUID(), "Rivale", new Coordinate(0, 64, 0, new ChunkCoord(3, 0, GUILD_WORLD)));
        when(territoryChunkRepository.findById(claimedChunk)).thenReturn(Optional.of(new GuildChunk(claimedChunk, otherGuild)));

        ClaimResult result = guildService.claimChunk(LEADER_ID, claimedChunk);

        assertEquals(ClaimResult.ALREADY_OTHER, result);
        verify(territoryChunkRepository, never()).save(any());
        verify(guildRepository, never()).save(any());
    }

    @Test
    void unclaimChunk_deletesOnlyUnclaimedChunk() {
        Guild claimingGuild = createGuildWithInitialChunks();
        ChunkCoord unclaimedChunk = new ChunkCoord(1, 1, GUILD_WORLD);

        UnclaimResult result = guildService.unclaimChunk(LEADER_ID, unclaimedChunk);

        assertEquals(UnclaimResult.SUCCESS, result);
        verify(territoryChunkRepository).deleteById(unclaimedChunk);
        verify(guildRepository, never()).save(any());
    }

    @Test
    void unclaimChunk_deletesNothingWhenChunkIsSpawn() {
        createGuildWithInitialChunks();

        UnclaimResult result = guildService.unclaimChunk(LEADER_ID, new ChunkCoord(0, 0, GUILD_WORLD));

        assertEquals(UnclaimResult.IS_SPAWN_CHUNK, result);
        verify(territoryChunkRepository, never()).deleteById(any());
    }

    private void allowGuildCreation(UUID founderId) {
        when(playerRepository.hasRequiredGuildRank(founderId)).thenReturn(true);
        when(moneyService.getPlayerMoney(founderId)).thenReturn(GUILD_COST);
        when(moneyService.payCreation(founderId, GUILD_COST)).thenReturn(true);
    }

    /**
     * Guilde du chef, au spawn (0, 0) de Novaterra, avec ses 9 chunks initiaux (-1 à 1).
     */
    private Guild createGuildWithInitialChunks() {
        Guild claimingGuild = new Guild(LEADER_ID, "Bastion", new Coordinate(0, 64, 0, new ChunkCoord(0, 0, GUILD_WORLD)));
        claimingGuild.claimInitialChunks();
        when(guildRepository.findByPlayer(LEADER_ID)).thenReturn(claimingGuild);
        return claimingGuild;
    }
}
