package onl.tesseract.srp.commission.domain.port.userside;

import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardLevels;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardPart;
import onl.tesseract.srp.commission.domain.model.board.GuildCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.model.board.SpawnCommissionBoard;
import onl.tesseract.srp.commission.domain.model.exception.CommissionBoardManagementNotAllowedException;
import onl.tesseract.srp.commission.domain.port.serverside.GuildMembershipPort;
import onl.tesseract.srp.common.domain.model.PlayerId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CommissionBoardAccessServiceTest {

    private static final GuildId GUILD_ID = new GuildId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId MEMBER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000010"));
    private static final PlayerId EXTERNAL = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000020"));
    private static final CommissionBoard GUILD_BOARD = new GuildCommissionBoard(new CommissionBoardId(1), GUILD_ID,
            CommissionBoardLevels.GUILD_BOARD_START, new UsageTaxRate(10));
    private static final CommissionBoard SPAWN_BOARD = new SpawnCommissionBoard(new CommissionBoardId(2), 4);

    private GuildMembershipPort guildMembershipPort;
    private CommissionBoardAccessService commissionBoardAccessService;

    @BeforeEach
    void setUp() {
        guildMembershipPort = mock(GuildMembershipPort.class);
        commissionBoardAccessService = new CommissionBoardAccessService(guildMembershipPort);
    }

    @Test
    void canAccessPart_opensTheGuildPartToMembersOnly() {
        // given
        when(guildMembershipPort.isMember(GUILD_ID, MEMBER)).thenReturn(true);

        // when / then
        assertTrue(commissionBoardAccessService.canAccessPart(MEMBER, GUILD_BOARD, CommissionBoardPart.GUILD));
        assertFalse(commissionBoardAccessService.canAccessPart(EXTERNAL, GUILD_BOARD, CommissionBoardPart.GUILD));
        assertTrue(commissionBoardAccessService.canAccessPart(EXTERNAL, GUILD_BOARD, CommissionBoardPart.PUBLIC));
    }

    @Test
    void findGuildMembersByBoard_listsTheMembersOfTheOwnerGuildAndNobodyAtTheSpawn() {
        // given
        when(guildMembershipPort.findMembersByGuild(GUILD_ID)).thenReturn(List.of(MEMBER));

        // when / then
        assertEquals(List.of(MEMBER), commissionBoardAccessService.findGuildMembersByBoard(GUILD_BOARD));
        assertEquals(List.of(), commissionBoardAccessService.findGuildMembersByBoard(SPAWN_BOARD));
    }

    @Test
    void canManageBoard_isAlwaysFalseOnTheSpawnBoard() {
        // when / then
        assertFalse(commissionBoardAccessService.canManageBoard(MEMBER, SPAWN_BOARD));
        verify(guildMembershipPort, never()).canManageBoard(any(), any());
    }

    @Test
    void getManagedBoard_givesTheGuildBoardToAManager() {
        // given
        when(guildMembershipPort.canManageBoard(GUILD_ID, MEMBER)).thenReturn(true);

        // when / then
        assertEquals(GUILD_BOARD, commissionBoardAccessService.getManagedBoard(MEMBER, GUILD_BOARD));
    }

    @Test
    void getManagedBoard_throwsWhenThePlayerCannotManageTheBoard() {
        // when / then
        assertThrows(CommissionBoardManagementNotAllowedException.class,
                () -> commissionBoardAccessService.getManagedBoard(EXTERNAL, GUILD_BOARD));
        assertThrows(CommissionBoardManagementNotAllowedException.class,
                () -> commissionBoardAccessService.getManagedBoard(MEMBER, SPAWN_BOARD));
    }
}
