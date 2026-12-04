package onl.tesseract.srp.commission.domain.port.serverside;

import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardLevels;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.GuildCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.model.board.SpawnCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import onl.tesseract.srp.commission.domain.model.exception.CommissionBoardNotFoundException;

import java.util.Optional;

/** Port de persistance des tableaux de commissions. */
public interface CommissionBoardRepository {
    /** Enregistre le tableau du spawn avec ce nombre de commissions par type, sans taxe ni commission terminée. */
    SpawnCommissionBoard createSpawnBoard(int slotsPerType);

    /** Enregistre le tableau d'une guilde avec les niveaux {@link CommissionBoardLevels#GUILD_BOARD_START} et cette taxe. */
    GuildCommissionBoard createGuildBoard(GuildId guildId, UsageTaxRate usageTaxRate);

    /**
     * Enregistre les niveaux et la taxe du tableau.
     *
     * @throws CommissionBoardNotFoundException si le tableau n'existe plus en base
     */
    void save(CommissionBoard commissionBoard);

    /**
     * @return le tableau
     * @throws CommissionBoardNotFoundException s'il n'existe pas
     */
    CommissionBoard getById(CommissionBoardId boardId);

    /** @return le tableau du spawn, ou {@link Optional#empty()} s'il n'a pas encore été créé */
    Optional<SpawnCommissionBoard> findSpawnBoard();

    /** @return le tableau de la guilde, ou {@link Optional#empty()} s'il n'a pas encore été créé */
    Optional<GuildCommissionBoard> findByGuild(GuildId guildId);

    /** Supprime le tableau de la guilde et ses commissions. Ne fait rien s'il n'existe pas. */
    void deleteByGuild(GuildId guildId);
}
