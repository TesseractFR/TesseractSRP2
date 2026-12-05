package onl.tesseract.srp.commission.adapter.serverside.guild;

import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.model.exception.NotEnoughBankMoneyException;
import onl.tesseract.srp.commission.domain.port.serverside.GuildBankPort;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import org.springframework.stereotype.Component;

/**
 * Banque des guildes pour l'amélioration des tableaux. Le module territory ne sait pas encore lire ni débiter la
 * banque sans passer par un joueur : en attendant, la banque est vue comme vide et toute amélioration payée par la
 * guilde est refusée.
 */
@Component
public class GuildServiceBankPort implements GuildBankPort {

    // TODO relier à GuildService quand la banque de guilde pourra être lue sans joueur (module territory).
    @Override
    public MoneyValue getBankBalance(GuildId guildId) {
        return MoneyValue.of(0);
    }

    // TODO relier à GuildService quand la banque de guilde pourra être débitée sans joueur (module territory).
    @Override
    public void withdraw(GuildId guildId, MoneyValue amount) {
        throw new NotEnoughBankMoneyException(guildId, amount);
    }
}
