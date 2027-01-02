package onl.tesseract.srp.player.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.player.domain.model.PlayerRank;
import onl.tesseract.srp.player.domain.model.SrpPlayer;
import onl.tesseract.srp.player.domain.model.event.PlayerRankChangedEvent;
import onl.tesseract.srp.player.domain.port.serverside.PlayerMoneyRepository;

/** Progression du joueur dans les grades SRP. */
public class PlayerRankService {

    private final SrpPlayerProfileService srpPlayerProfileService;
    private final PlayerMoneyRepository playerMoneyRepository;
    private final EventPublisher eventPublisher;

    public PlayerRankService(@NonNull SrpPlayerProfileService srpPlayerProfileService,
                             @NonNull PlayerMoneyRepository playerMoneyRepository,
                             @NonNull EventPublisher eventPublisher) {
        this.srpPlayerProfileService = srpPlayerProfileService;
        this.playerMoneyRepository = playerMoneyRepository;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Donne directement un grade au joueur, avec le titre correspondant, et publie {@link PlayerRankChangedEvent}.
     *
     * @return {@code false} si le joueur a déjà ce grade, rien n'est alors modifié
     */
    public boolean changeRank(PlayerId playerId, PlayerRank rank) {
        SrpPlayer player = srpPlayerProfileService.getPlayer(playerId);
        if (player.getRank() == rank) return false;
        player.setRank(rank);
        synchronizeTitle(player);
        srpPlayerProfileService.savePlayer(player);
        eventPublisher.publish(new PlayerRankChangedEvent(playerId.value(), rank));
        return true;
    }

    /**
     * Achète le grade suivant en débitant son coût du solde du joueur, met à jour son titre,
     * journalise le paiement et publie {@link PlayerRankChangedEvent} avec le nouveau grade.
     *
     * @return {@code false} si le joueur a déjà le dernier grade ou n'a pas assez d'argent
     */
    public boolean buyNextRank(PlayerId playerId) {
        SrpPlayer player = srpPlayerProfileService.getPlayer(playerId);
        PlayerRank nextRank = player.getRank().next();
        if(nextRank == null) {
            return false;
        }
        if(!playerMoneyRepository.canPay(player.getAccountId(),nextRank.getCost())){
            return false;
        }

        playerMoneyRepository.payRank(player.getAccountId(),nextRank);
        player.setRank(nextRank);
        synchronizeTitle(player);
        srpPlayerProfileService.savePlayer(player);
        eventPublisher.publish(new PlayerRankChangedEvent(playerId.value(), nextRank));
        return true;
    }

    /** Le titre affiché suit toujours le grade. */
    private void synchronizeTitle(SrpPlayer player) {
        player.setTitleID(player.getRank().getTitle().getId());
    }
}
