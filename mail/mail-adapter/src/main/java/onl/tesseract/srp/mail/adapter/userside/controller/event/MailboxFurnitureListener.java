package onl.tesseract.srp.mail.adapter.userside.controller.event;

import dev.lone.itemsadder.api.Events.FurnitureBreakEvent;
import dev.lone.itemsadder.api.Events.FurniturePlacedEvent;
import dev.lone.itemsadder.api.Events.FurniturePrePlaceEvent;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.mapper.MailboxLocationMapper;
import onl.tesseract.srp.mail.adapter.userside.controller.message.MailMessageFormatter;
import onl.tesseract.srp.mail.domain.model.exception.MailException;
import onl.tesseract.srp.mail.domain.port.userside.MailboxPlacementService;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;

/** Relie le meuble ItemsAdder à la boîte aux lettres du joueur qui le pose. */
@Component
public class MailboxFurnitureListener implements Listener {
    /** Identifiant du meuble dans la configuration ItemsAdder du serveur. */
    private static final String MAILBOX_FURNITURE = "tesseract:mailbox";

    private final MailboxPlacementService mailboxPlacementService;
    private final MailMessageFormatter mailMessageFormatter;

    public MailboxFurnitureListener(MailboxPlacementService mailboxPlacementService, MailMessageFormatter mailMessageFormatter) {
        this.mailboxPlacementService = mailboxPlacementService;
        this.mailMessageFormatter = mailMessageFormatter;
    }

    /** Refuse la pose avant que le meuble n'apparaisse, pour que le joueur garde son item. */
    @EventHandler(ignoreCancelled = true)
    public void onFurniturePrePlace(FurniturePrePlaceEvent event) {
        if (!MAILBOX_FURNITURE.equals(event.getNamespacedID())) {
            return;
        }
        cancelIfRefused(event, event.getPlayer(), () -> mailboxPlacementService.checkPlacement(
                toPlayerId(event.getPlayer()), MailboxLocationMapper.toMailboxLocation(event.getLocation())));
    }

    /** Enregistre la boîte à la position de l'entité posée : c'est elle que donnent ensuite le clic et la casse. */
    @EventHandler(ignoreCancelled = true)
    public void onFurniturePlaced(FurniturePlacedEvent event) {
        if (!MAILBOX_FURNITURE.equals(event.getNamespacedID())) {
            return;
        }
        Location location = event.getBukkitEntity().getLocation();
        cancelIfRefused(event, event.getPlayer(), () -> mailboxPlacementService.place(
                toPlayerId(event.getPlayer()), MailboxLocationMapper.toMailboxLocation(location)));
    }

    /** Casser la boîte ne perd aucune lettre : le courrier est rangé par joueur. */
    @EventHandler(ignoreCancelled = true)
    public void onFurnitureBreak(FurnitureBreakEvent event) {
        if (!MAILBOX_FURNITURE.equals(event.getNamespacedID())) {
            return;
        }
        Location location = event.getBukkitEntity().getLocation();
        cancelIfRefused(event, event.getPlayer(), () -> mailboxPlacementService.remove(
                toPlayerId(event.getPlayer()), MailboxLocationMapper.toMailboxLocation(location)));
    }

    private void cancelIfRefused(Cancellable event, Player player, Runnable action) {
        try {
            action.run();
        } catch (MailException refusal) {
            event.setCancelled(true);
            player.sendMessage(mailMessageFormatter.formatRefusal(refusal));
        }
    }

    private static PlayerId toPlayerId(Player player) {
        return new PlayerId(player.getUniqueId());
    }
}
