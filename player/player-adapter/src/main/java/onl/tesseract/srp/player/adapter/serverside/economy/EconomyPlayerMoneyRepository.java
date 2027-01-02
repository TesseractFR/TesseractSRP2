package onl.tesseract.srp.player.adapter.serverside.economy;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.AccountId;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.economy.domain.model.transaction.TransactionReason;
import onl.tesseract.srp.economy.domain.model.transaction.TransactionSubReason;
import onl.tesseract.srp.economy.domain.port.userside.AccountCreationService;
import onl.tesseract.srp.economy.domain.port.userside.AccountTransactionService;
import onl.tesseract.srp.player.domain.model.MoneyMovementReason;
import onl.tesseract.srp.player.domain.model.PlayerRank;
import onl.tesseract.srp.player.domain.port.serverside.PlayerMoneyRepository;
import org.springframework.stereotype.Component;

/** Garde l'argent des joueurs sur les comptes du module économie. */
@Component
public class EconomyPlayerMoneyRepository implements PlayerMoneyRepository {

    private final AccountCreationService accountCreationService;
    private final AccountTransactionService accountTransactionService;

    public EconomyPlayerMoneyRepository(@NonNull AccountCreationService accountCreationService,
                                        @NonNull AccountTransactionService accountTransactionService) {
        this.accountCreationService = accountCreationService;
        this.accountTransactionService = accountTransactionService;
    }

    @Override
    public AccountId initAccount() {
        return accountCreationService.createAccount();
    }

    @Override
    public MoneyValue getBalance(AccountId accountId) {
        return new MoneyValue(accountTransactionService.getBalance(accountId).value());
    }

    @Override
    public boolean canPay(AccountId accountId, MoneyValue amount) {
        return accountTransactionService.getBalance(accountId).value().compareTo(amount.value()) >= 0;
    }

    @Override
    public void credit(AccountId accountId, MoneyValue amount, MoneyMovementReason reason) {
        accountTransactionService.credit(accountId, amount, new TransactionReason(reason.reason()),
                new TransactionSubReason(reason.subReason()), reason.detail());
    }

    @Override
    public void debit(AccountId accountId, MoneyValue amount, MoneyMovementReason reason) {
        accountTransactionService.debit(accountId, amount, new TransactionReason(reason.reason()),
                new TransactionSubReason(reason.subReason()), reason.detail());
    }

    @Override
    public void payRank(AccountId accountId, PlayerRank rank) {
        debit(accountId, rank.getCost(), new MoneyMovementReason("Player", "Rank", rank.name()));
    }
}
