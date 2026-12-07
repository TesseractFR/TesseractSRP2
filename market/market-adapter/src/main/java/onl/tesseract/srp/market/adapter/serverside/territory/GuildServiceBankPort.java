package onl.tesseract.srp.market.adapter.serverside.territory;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughGuildMoneyException;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildBankPort;
import onl.tesseract.srp.territory.domain.port.userside.guild.GuildService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Banque des guildes pour les shops de guilde, au moyen de {@link GuildService}. Le nom du bean est explicite car le
 * module des commissions déclare une classe du même nom.
 */
@Component("marketGuildBankPort")
public class GuildServiceBankPort implements GuildBankPort {
    private static final BigDecimal MAX_BALANCE = BigDecimal.valueOf(Integer.MAX_VALUE);

    private final GuildService guildService;

    public GuildServiceBankPort(GuildService guildService) {
        this.guildService = guildService;
    }

    /** Une banque tient dans un {@code int} : un montant plus grand ne peut jamais être payé. */
    @Override
    public void withdraw(GuildId guildId, MoneyValue amount) {
        if (amount.value().compareTo(MAX_BALANCE) > 0 || !guildService.payFromBank(guildId.value(), amount.value().intValueExact())) {
            throw new NotEnoughGuildMoneyException(guildId, amount);
        }
    }

    /** Le montant versé vient toujours d'un paiement débité avant : il tient dans une banque. */
    @Override
    public void deposit(GuildId guildId, MoneyValue amount) {
        guildService.depositToBank(guildId.value(), amount.value().intValueExact());
    }
}
