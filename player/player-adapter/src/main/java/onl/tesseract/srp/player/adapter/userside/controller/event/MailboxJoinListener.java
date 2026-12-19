package onl.tesseract.srp.player.adapter.userside.controller.event;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.adapter.userside.controller.message.MailboxMessageFormatter;
import onl.tesseract.srp.player.domain.port.userside.MailboxRetrievalService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

/** Prévient le joueur, à sa connexion, que des objets l'attendent dans sa boîte aux lettres. */
@Component
public class MailboxJoinListener implements Listener {
    private final MailboxRetrievalService mailboxRetrievalService;
    private final MailboxMessageFormatter mailboxMessageFormatter;

    public MailboxJoinListener(MailboxRetrievalService mailboxRetrievalService, MailboxMessageFormatter mailboxMessageFormatter) {
        this.mailboxRetrievalService = mailboxRetrievalService;
        this.mailboxMessageFormatter = mailboxMessageFormatter;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        int itemCount = mailboxRetrievalService.countItems(new PlayerId(event.getPlayer().getUniqueId()));
        if (itemCount > 0) {
            event.getPlayer().sendMessage(mailboxMessageFormatter.formatWaitingItems(itemCount));
        }
    }
}
