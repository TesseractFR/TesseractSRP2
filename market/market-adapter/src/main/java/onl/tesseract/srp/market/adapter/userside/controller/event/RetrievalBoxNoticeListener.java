package onl.tesseract.srp.market.adapter.userside.controller.event;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.port.userside.auction.RetrievalBoxService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

/** Prévient le joueur, à sa connexion, que des objets l'attendent dans sa boîte de retrait. */
@Component
public class RetrievalBoxNoticeListener implements Listener {

    private final RetrievalBoxService retrievalBoxService;
    private final MarketMessageFormatter marketMessageFormatter;

    public RetrievalBoxNoticeListener(RetrievalBoxService retrievalBoxService, MarketMessageFormatter marketMessageFormatter) {
        this.retrievalBoxService = retrievalBoxService;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        int itemCount = retrievalBoxService.findItemsByOwner(new PlayerId(event.getPlayer().getUniqueId())).size();
        if (itemCount > 0) {
            event.getPlayer().sendMessage(marketMessageFormatter.formatRetrievalBoxNotice(itemCount));
        }
    }
}
