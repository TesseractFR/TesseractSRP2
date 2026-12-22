package onl.tesseract.srp.mail.adapter.userside.controller.event;

import dev.lone.itemsadder.api.CustomFurniture;
import dev.lone.itemsadder.api.Events.FurnitureBreakEvent;
import dev.lone.itemsadder.api.Events.FurniturePlacedEvent;
import dev.lone.itemsadder.api.Events.FurniturePrePlaceEvent;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.mapper.MailboxLocationMapper;
import onl.tesseract.srp.mail.adapter.userside.controller.dialog.MailWriter;
import onl.tesseract.srp.mail.adapter.userside.controller.menu.MailboxOpener;
import onl.tesseract.srp.mail.adapter.userside.controller.message.MailMessageFormatter;
import onl.tesseract.srp.mail.domain.model.exception.MailException;
import onl.tesseract.srp.mail.domain.model.mailbox.Mailbox;
import onl.tesseract.srp.mail.domain.model.mailbox.MailboxLocation;
import onl.tesseract.srp.mail.domain.port.userside.MailboxAccessService;
import onl.tesseract.srp.mail.domain.port.userside.MailboxPlacementService;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Relie le meuble ItemsAdder à la boîte aux lettres du joueur qui le pose. */
@Component
public class MailboxFurnitureListener implements Listener {
    /** Identifiant du meuble dans la configuration ItemsAdder du serveur. */
    private static final String MAILBOX_FURNITURE = "tesseract:mailbox";

    private final MailboxPlacementService mailboxPlacementService;
    private final MailboxAccessService mailboxAccessService;
    private final MailboxOpener mailboxOpener;
    private final MailWriter mailWriter;
    private final MailMessageFormatter mailMessageFormatter;

    public MailboxFurnitureListener(MailboxPlacementService mailboxPlacementService, MailboxAccessService mailboxAccessService,
                                    MailboxOpener mailboxOpener, MailWriter mailWriter, MailMessageFormatter mailMessageFormatter) {
        this.mailboxPlacementService = mailboxPlacementService;
        this.mailboxAccessService = mailboxAccessService;
        this.mailboxOpener = mailboxOpener;
        this.mailWriter = mailWriter;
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

    /**
     * Passe avant la protection des campements et annule le clic : elle ne voit pas le visiteur qui vient écrire et ne lui
     * affiche pas de refus. Le clic gauche n'est pas concerné, pour que le propriétaire puisse casser sa boîte.
     */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onMailboxClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Optional.ofNullable(event.getClickedBlock())
                .flatMap(block -> Optional.ofNullable(CustomFurniture.byAlreadySpawned(block)))
                .filter(furniture -> MAILBOX_FURNITURE.equals(furniture.getNamespacedID()))
                .ifPresent(furniture -> {
                    event.setCancelled(true);
                    // Le jeu envoie un clic par main : un seul ouvre la boîte.
                    if (event.getHand() == EquipmentSlot.HAND) {
                        openMailbox(event.getPlayer(), MailboxLocationMapper.toMailboxLocation(furniture.getEntity().getLocation()));
                    }
                });
    }

    private void openMailbox(Player player, MailboxLocation location) {
        mailboxAccessService.findMailboxByLocation(location)
                .ifPresentOrElse(mailbox -> openMailbox(player, mailbox),
                        () -> player.sendMessage(mailMessageFormatter.formatMailboxOutOfService()));
    }

    /** Le propriétaire lit son courrier, un visiteur lui écrit. */
    private void openMailbox(Player player, Mailbox mailbox) {
        if (mailbox.isOwnedBy(toPlayerId(player))) {
            mailboxOpener.openOwnMailbox(player);
        } else {
            mailWriter.writeTo(player, mailbox.owner());
        }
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
