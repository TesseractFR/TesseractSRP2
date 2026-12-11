package onl.tesseract.srp.commission.adapter.serverside.guild;

import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.port.serverside.GuildIncomePort;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import org.springframework.stereotype.Component;

/**
 * Taxe et XP versées aux guildes par les livraisons. Le module territory ne sait pas encore créditer la banque ni
 * donner de l'XP sans passer par un joueur : en attendant, rien n'est versé.
 */
@Component
public class GuildServiceIncomePort implements GuildIncomePort {

    // TODO relier à GuildService quand la guilde pourra recevoir argent et XP sans joueur (module territory).
    @Override
    public void addCommissionIncome(GuildId guildId, MoneyValue usageTax, int xp) {
        // Rien à verser tant que territory n'expose pas l'opération.
    }
}
