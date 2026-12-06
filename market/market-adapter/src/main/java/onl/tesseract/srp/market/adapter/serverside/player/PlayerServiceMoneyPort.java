package onl.tesseract.srp.market.adapter.serverside.player;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughPlayerMoneyException;
import onl.tesseract.srp.market.domain.port.serverside.PlayerMoneyPort;
import onl.tesseract.srp.player.domain.port.userside.PlayerMoneyService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Débite et crédite le solde des joueurs au moyen de {@link PlayerMoneyService}. */
@Component
public class PlayerServiceMoneyPort implements PlayerMoneyPort {
    private static final BigDecimal MAX_BALANCE = BigDecimal.valueOf(Integer.MAX_VALUE);

    private final PlayerMoneyService playerMoneyService;

    public PlayerServiceMoneyPort(PlayerMoneyService playerMoneyService) {
        this.playerMoneyService = playerMoneyService;
    }

    /** Un solde tient dans un {@code int} : un montant plus grand ne peut jamais être payé. */
    @Override
    public void withdraw(PlayerId player, MoneyValue amount) {
        if (amount.value().compareTo(MAX_BALANCE) > 0 || !playerMoneyService.removeMoney(player, amount.value().intValueExact())) {
            throw new NotEnoughPlayerMoneyException(player, amount);
        }
    }

    /** Le montant versé vient toujours d'un paiement débité avant : il tient dans un solde. */
    @Override
    public void deposit(PlayerId player, MoneyValue amount) {
        playerMoneyService.addMoney(player, amount.value().intValueExact());
    }
}
