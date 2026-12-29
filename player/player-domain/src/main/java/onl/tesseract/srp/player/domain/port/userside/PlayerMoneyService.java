package onl.tesseract.srp.player.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.AccountId;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.domain.model.MoneyMovementReason;
import onl.tesseract.srp.player.domain.port.serverside.PlayerMoneyRepository;

/** Gestion du solde d'argent d'un joueur. */
public class PlayerMoneyService {

    private final SrpPlayerProfileService srpPlayerProfileService;
    private final PlayerMoneyRepository playerMoneyRepository;

    public PlayerMoneyService(@NonNull SrpPlayerProfileService srpPlayerProfileService,
                              @NonNull PlayerMoneyRepository playerMoneyRepository) {
        this.srpPlayerProfileService = srpPlayerProfileService;
        this.playerMoneyRepository = playerMoneyRepository;
    }

    /** Renvoie le solde du joueur en lys. */
    public MoneyValue getBalance(@NonNull PlayerId playerId) {
        return playerMoneyRepository.getBalance(accountOf(playerId));
    }

    /** Ajoute de l'argent au joueur. */
    public void addMoney(@NonNull PlayerId playerId, @NonNull MoneyValue amount, @NonNull MoneyMovementReason reason) {
        playerMoneyRepository.credit(accountOf(playerId), amount, reason);
    }

    /**
     * Retire de l'argent au joueur.
     *
     * @return {@code false} si le joueur n'a pas assez d'argent, rien n'est alors modifié
     */
    public boolean removeMoney(@NonNull PlayerId playerId, @NonNull MoneyValue amount, @NonNull MoneyMovementReason reason) {
        AccountId accountId = accountOf(playerId);
        if (!playerMoneyRepository.canPay(accountId, amount)) return false;
        playerMoneyRepository.debit(accountId, amount, reason);
        return true;
    }

    /** Don d'argent fait par le staff. */
    public void addMoneyAsStaff(@NonNull PlayerId playerId, @NonNull MoneyValue amount) {
        addMoney(playerId, amount, new MoneyMovementReason("Staff", "Give", ""));
    }

    /**
     * Retrait d'argent fait par le staff.
     *
     * @return {@code false} si le joueur n'a pas assez d'argent, rien n'est alors modifié
     */
    public boolean removeMoneyAsStaff(@NonNull PlayerId playerId, @NonNull MoneyValue amount) {
        return removeMoney(playerId, amount, new MoneyMovementReason("Staff", "Take", ""));
    }

    private AccountId accountOf(PlayerId playerId) {
        return srpPlayerProfileService.getPlayer(playerId).getAccountId();
    }
}
