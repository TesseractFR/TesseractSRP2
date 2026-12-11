package onl.tesseract.srp.commission.adapter.serverside.jpa;

import onl.tesseract.srp.commission.adapter.serverside.jpa.entity.CommissionBoardEntity;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardId;
import onl.tesseract.srp.commission.domain.model.board.CommissionBoardLevels;
import onl.tesseract.srp.commission.domain.model.board.GuildCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.model.board.SpawnCommissionBoard;
import onl.tesseract.srp.commission.domain.model.board.UsageTaxRate;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Convertit les tableaux du domaine en entités JPA et inversement. La colonne de la taxe garde un taux
 * décimal (0,25 pour 25 %), comme dans les bases existantes ; le domaine manipule un pourcentage entier.
 */
@Component
public class CommissionBoardMapper {

    /** @return l'entité du tableau du spawn, sans identifiant, que la base complète à l'insertion */
    public CommissionBoardEntity toNewSpawnBoardEntity(int slotsPerType) {
        return toNewEntity(CommissionBoardLevels.forSpawnBoard(slotsPerType), UsageTaxRate.ZERO);
    }

    /** @return l'entité d'un tableau de guilde neuf, sans identifiant, que la base complète à l'insertion */
    public CommissionBoardEntity toNewGuildBoardEntity(GuildId guildId, UsageTaxRate usageTaxRate) {
        CommissionBoardEntity entity = toNewEntity(CommissionBoardLevels.GUILD_BOARD_START, usageTaxRate);
        entity.setGuildId(guildId.value().toString());
        return entity;
    }

    /** Recopie dans l'entité ce que le domaine peut modifier : niveaux et, sur un tableau de guilde, taxe. */
    public void copyChanges(CommissionBoard commissionBoard, CommissionBoardEntity entity) {
        copyLevels(commissionBoard.getLevels(), entity);
        if (commissionBoard instanceof GuildCommissionBoard guildBoard) {
            entity.setUsageTaxRate(toColumnRate(guildBoard.getUsageTaxRate()));
        }
    }

    /** @return le tableau du spawn ou un tableau de guilde, selon que l'entité a une guilde */
    public CommissionBoard toDomain(CommissionBoardEntity entity) {
        return entity.getGuildId() == null ? toSpawnBoard(entity) : toGuildBoard(entity);
    }

    public SpawnCommissionBoard toSpawnBoard(CommissionBoardEntity entity) {
        return new SpawnCommissionBoard(new CommissionBoardId(entity.getId()), entity.getHarvestSlots());
    }

    public GuildCommissionBoard toGuildBoard(CommissionBoardEntity entity) {
        CommissionBoardLevels levels = new CommissionBoardLevels(entity.getBoardTier(), entity.getMaxHarvestTier(),
                entity.getMaxCraftTier(), entity.getHarvestSlots(), entity.getCraftSlots(), entity.getMoneyBonusLevel());
        return new GuildCommissionBoard(new CommissionBoardId(entity.getId()), new GuildId(UUID.fromString(entity.getGuildId())),
                levels, new UsageTaxRate((int) Math.round(entity.getUsageTaxRate() * 100)));
    }

    private static CommissionBoardEntity toNewEntity(CommissionBoardLevels levels, UsageTaxRate usageTaxRate) {
        CommissionBoardEntity entity = new CommissionBoardEntity();
        copyLevels(levels, entity);
        entity.setUsageTaxRate(toColumnRate(usageTaxRate));
        entity.setCompletedCommissionCount(0);
        return entity;
    }

    private static double toColumnRate(UsageTaxRate usageTaxRate) {
        return usageTaxRate.percent() / 100.0;
    }

    private static void copyLevels(CommissionBoardLevels levels, CommissionBoardEntity entity) {
        entity.setBoardTier(levels.boardTier());
        entity.setMaxHarvestTier(levels.maxHarvestTier());
        entity.setMaxCraftTier(levels.maxCraftTier());
        entity.setHarvestSlots(levels.harvestSlots());
        entity.setCraftSlots(levels.craftSlots());
        entity.setMoneyBonusLevel(levels.moneyBonusLevel());
    }
}
