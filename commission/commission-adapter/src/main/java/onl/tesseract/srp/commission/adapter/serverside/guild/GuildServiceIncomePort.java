package onl.tesseract.srp.commission.adapter.serverside.guild;

import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.port.serverside.GuildIncomePort;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.territory.domain.port.userside.guild.GuildService;
import org.springframework.stereotype.Component;

/**
 * Verse aux guildes la taxe et l'XP des livraisons au moyen de {@link GuildService}, qui publie aussi leurs montées
 * de niveau.
 */
@Component
public class GuildServiceIncomePort implements GuildIncomePort {

    private final GuildService guildService;

    public GuildServiceIncomePort(GuildService guildService) {
        this.guildService = guildService;
    }

    /** La taxe vient d'un gain arrondi à l'unité : elle tient dans une banque. */
    @Override
    public void addCommissionIncome(GuildId guildId, MoneyValue usageTax, int xp) {
        if (usageTax.value().signum() > 0) {
            guildService.depositToBank(guildId.value(), usageTax.value().intValueExact());
        }
        if (xp > 0) {
            guildService.addXp(guildId.value(), xp);
        }
    }
}
