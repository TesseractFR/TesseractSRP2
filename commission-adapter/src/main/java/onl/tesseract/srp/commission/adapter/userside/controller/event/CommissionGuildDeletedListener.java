package onl.tesseract.srp.commission.adapter.userside.controller.event;

import onl.tesseract.srp.commission.domain.model.board.GuildId;
import onl.tesseract.srp.commission.domain.port.userside.CommissionBoardService;
import onl.tesseract.srp.territory.domain.model.guild.event.GuildDeletedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Supprime de la base le tableau d'une guilde et ses commissions quand la guilde est supprimée.
 * Le meuble posé dans le monde n'est pas retiré.
 */
@Component
public class CommissionGuildDeletedListener {

    private final CommissionBoardService commissionBoardService;

    public CommissionGuildDeletedListener(CommissionBoardService commissionBoardService) {
        this.commissionBoardService = commissionBoardService;
    }

    @EventListener
    public void onGuildDeleted(GuildDeletedEvent event) {
        commissionBoardService.deleteGuildBoard(new GuildId(event.guildId()));
    }
}
