package onl.tesseract.srp.market.adapter.serverside.territory;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughGuildMoneyException;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildBankPort;
import org.springframework.stereotype.Component;

/**
 * Banque des guildes pour les shops de guilde. Le module territory ne sait pas encore créditer ni débiter la banque
 * sans passer par un joueur : les shops de guilde restent fermés en attendant (voir {@code YamlShopLimitPort}),
 * donc ces méthodes ne sont pas appelées. Le nom du bean est explicite car le module des commissions déclare une
 * classe du même nom.
 */
@Component("marketGuildBankPort")
public class GuildServiceBankPort implements GuildBankPort {

    // TODO relier à GuildService quand la banque de guilde pourra être débitée sans joueur (module territory).
    @Override
    public void withdraw(GuildId guildId, MoneyValue amount) {
        throw new NotEnoughGuildMoneyException(guildId, amount);
    }

    // TODO relier à GuildService quand la banque de guilde pourra être créditée sans joueur (module territory).
    @Override
    public void deposit(GuildId guildId, MoneyValue amount) {
        // Les shops de guilde sont fermés tant que ce port n'est pas relié : rien n'arrive ici.
    }
}
