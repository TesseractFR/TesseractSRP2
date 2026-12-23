package onl.tesseract.srp.mail.adapter.serverside.player;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.exception.NotEnoughMoneyForPostageException;
import onl.tesseract.srp.mail.domain.port.serverside.PostagePaymentPort;
import onl.tesseract.srp.player.domain.port.userside.PlayerMoneyService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Débite et rembourse les frais de port au moyen de {@link PlayerMoneyService}. */
@Component
public class PlayerServicePostagePaymentPort implements PostagePaymentPort {
    private static final BigDecimal MAX_BALANCE = BigDecimal.valueOf(Integer.MAX_VALUE);

    private final PlayerMoneyService playerMoneyService;

    public PlayerServicePostagePaymentPort(PlayerMoneyService playerMoneyService) {
        this.playerMoneyService = playerMoneyService;
    }

    /** Un solde tient dans un {@code int} : un montant plus grand ne peut jamais être payé. */
    @Override
    public void withdraw(PlayerId player, MoneyValue postage) {
        if (postage.value().compareTo(MAX_BALANCE) > 0 || !playerMoneyService.removeMoney(player, postage.value().intValueExact())) {
            throw new NotEnoughMoneyForPostageException(player, postage);
        }
    }

    /** Le montant rendu vient d'être débité : il tient dans un solde. */
    @Override
    public void refund(PlayerId player, MoneyValue postage) {
        playerMoneyService.addMoney(player, postage.value().intValueExact());
    }
}
