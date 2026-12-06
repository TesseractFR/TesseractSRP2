package onl.tesseract.srp.territory.domain.port.userside.guild;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.Coordinate;
import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.territory.domain.model.guild.Guild;
import onl.tesseract.srp.territory.domain.model.guild.event.GuildLevelUpEvent;
import onl.tesseract.srp.territory.domain.port.serverside.GuildRepository;
import onl.tesseract.srp.territory.domain.port.serverside.PlayerGuildMessagingRepository;
import onl.tesseract.srp.territory.domain.port.serverside.SrpPlayerRepository;
import onl.tesseract.srp.territory.domain.port.serverside.TerritoryChunkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GuildServiceTest {
    private static final UUID LEADER_ID = UUID.randomUUID();

    private GuildRepository guildRepository;
    private EventPublisher eventPublisher;
    private GuildService guildService;
    private Guild guild;

    @BeforeEach
    void setUp() {
        guildRepository = mock(GuildRepository.class);
        eventPublisher = mock(EventPublisher.class);
        guildService = new GuildService(guildRepository, mock(TerritoryChunkRepository.class), mock(SrpPlayerRepository.class),
                eventPublisher, mock(MoneyService.class), mock(PlayerGuildMessagingRepository.class));
        guild = new Guild(LEADER_ID, "Guilde", new Coordinate(0, 0, 0, new ChunkCoord(0, 0, "guildWorld")));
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
}
