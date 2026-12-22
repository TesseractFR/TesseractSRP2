package onl.tesseract.srp.mail.adapter.userside.controller.event;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.userside.controller.message.MailMessageFormatter;
import onl.tesseract.srp.mail.domain.port.userside.MailReadingService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

/** Rappelle au joueur qui se connecte combien de lettres il n'a pas encore lues. */
@Component
public class UnreadMailJoinListener implements Listener {
    private final MailReadingService mailReadingService;
    private final MailMessageFormatter mailMessageFormatter;

    public UnreadMailJoinListener(MailReadingService mailReadingService, MailMessageFormatter mailMessageFormatter) {
        this.mailReadingService = mailReadingService;
        this.mailMessageFormatter = mailMessageFormatter;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        int unreadCount = mailReadingService.countUnread(new PlayerId(player.getUniqueId()));
        if (unreadCount > 0) {
            player.sendMessage(mailMessageFormatter.formatUnreadCount(unreadCount));
        }
    }
}
