package onl.tesseract.srp.commission.domain.port.userside;

import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardLevels;
import onl.tesseract.srp.commission.domain.model.board.GuildCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import onl.tesseract.srp.commission.domain.model.exception.CommissionBoardManagementNotAllowedException;
import onl.tesseract.srp.commission.domain.model.exception.InvalidUsageTaxRateException;
import onl.tesseract.srp.commission.domain.port.serverside.CommissionBoardRepository;
import onl.tesseract.srp.commission.domain.port.serverside.GuildMembershipPort;
import onl.tesseract.srp.common.domain.model.PlayerId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CommissionBoardTaxServiceTest {

    private static final CommissionBoardId GUILD_BOARD_ID = new CommissionBoardId(1);
    private static final GuildId GUILD_ID = new GuildId(UUID.fromString("00000000-0000-0000-0000-000000000001"));
    private static final PlayerId MANAGER = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000010"));
    private static final PlayerId EXTERNAL = new PlayerId(UUID.fromString("00000000-0000-0000-0000-000000000020"));
    private static final UsageTaxRate USAGE_TAX_RATE = new UsageTaxRate(25);

    private CommissionBoardRepository commissionBoardRepository;
    private CommissionBoardTaxService commissionBoardTaxService;
    private GuildCommissionBoard guildBoard;

    @BeforeEach
    void setUp() {
        commissionBoardRepository = mock(CommissionBoardRepository.class);
        CommissionBoardService commissionBoardService = mock(CommissionBoardService.class);
        GuildMembershipPort guildMembershipPort = mock(GuildMembershipPort.class);
        commissionBoardTaxService = new CommissionBoardTaxService(commissionBoardRepository, commissionBoardService,
                new CommissionBoardAccessService(guildMembershipPort));
        guildBoard = new GuildCommissionBoard(GUILD_BOARD_ID, GUILD_ID, CommissionBoardLevels.GUILD_BOARD_START, USAGE_TAX_RATE);

        when(commissionBoardService.getById(GUILD_BOARD_ID)).thenReturn(guildBoard);
        when(guildMembershipPort.canManageBoard(GUILD_ID, MANAGER)).thenReturn(true);
    }

    @Test
    void changeUsageTax_savesTheNewRate() {
        // when
        commissionBoardTaxService.changeUsageTax(MANAGER, GUILD_BOARD_ID, 10);

        // then
        assertEquals(new UsageTaxRate(10), guildBoard.getUsageTaxRate());
        verify(commissionBoardRepository).save(guildBoard);
    }

    @Test
    void changeUsageTax_throwsAndSavesNothingOutsideTheAllowedRange() {
        // when / then
        assertThrows(InvalidUsageTaxRateException.class,
                () -> commissionBoardTaxService.changeUsageTax(MANAGER, GUILD_BOARD_ID, 60));
        verify(commissionBoardRepository, never()).save(any());
    }

    @Test
    void changeUsageTax_throwsAndKeepsTheRateWhenThePlayerCannotManageTheBoard() {
        // when / then
        assertThrows(CommissionBoardManagementNotAllowedException.class,
                () -> commissionBoardTaxService.changeUsageTax(EXTERNAL, GUILD_BOARD_ID, 10));
        assertEquals(USAGE_TAX_RATE, guildBoard.getUsageTaxRate());
    }
}
