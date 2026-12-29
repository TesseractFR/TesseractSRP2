package onl.tesseract.srp.player.domain.port.serverside;

import onl.tesseract.srp.common.domain.model.AccountId;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.player.domain.model.MoneyMovementReason;
import onl.tesseract.srp.player.domain.model.PlayerRank;

public interface PlayerMoneyRepository {

    AccountId initAccount();

    /** Renvoie le solde du compte. */
    MoneyValue getBalance(AccountId accountId);

    /** Indique si le solde du compte couvre le montant. */
    boolean canPay(AccountId accountId, MoneyValue amount);

    /** Ajoute le montant au compte et l'inscrit dans l'historique. */
    void credit(AccountId accountId, MoneyValue amount, MoneyMovementReason reason);

    /** Débite le compte sans contrôler le solde, et l'inscrit dans l'historique. */
    void debit(AccountId accountId, MoneyValue amount, MoneyMovementReason reason);

    /** Débite le coût du grade et l'inscrit dans l'historique. */
    void payRank(AccountId accountId, PlayerRank rank);

}
