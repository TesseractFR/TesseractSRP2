package onl.tesseract.srp.mail.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.Tick;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.service.ServiceContainer;
import onl.tesseract.lib.task.TaskScheduler;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButton;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButtonItems;
import onl.tesseract.srp.mail.adapter.mapper.ItemSnapshotMapper;
import onl.tesseract.srp.mail.adapter.userside.controller.message.MailMessageFormatter;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.exception.ItemNotSendableException;
import onl.tesseract.srp.mail.domain.model.exception.TooManyAttachmentsException;
import onl.tesseract.srp.mail.domain.port.userside.MailSendingService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;

import static net.kyori.adventure.text.Component.text;

/**
 * Choix des objets à joindre : un clic sur une pile de l'inventaire la joint, un second clic la retire. Aucun objet ne
 * bouge. Fermer le menu, avec le bouton ou la touche Échap, ramène à la lettre en cours d'écriture.
 */
public class MailAttachmentMenu extends Menu {
    private static final String BACKGROUND_ID = "tesseract:mail_attachment_menu";
    private static final int INFORMATION_SLOT = 13;
    private static final int CONFIRM_SLOT = 22;
    /** Les autres fermetures (mort, déconnexion, autre menu) abandonnent la lettre. */
    private static final Set<InventoryCloseEvent.Reason> RETURNING_REASONS =
            EnumSet.of(InventoryCloseEvent.Reason.PLAYER, InventoryCloseEvent.Reason.PLUGIN);

    private final MailAttachmentSelection selection;
    private final MailSendingService mailSendingService;
    private final MailMessageFormatter mailMessageFormatter;
    private final IntFunction<List<Component>> postageLines;
    private final Runnable onReturn;

    /**
     * @param postageLines donne les lignes de frais de port à afficher pour un nombre d'objets joints, aucune si c'est gratuit
     * @param onReturn     ramène le joueur à la lettre qu'il écrit
     */
    public MailAttachmentMenu(MailAttachmentSelection selection, MailSendingService mailSendingService,
                              MailMessageFormatter mailMessageFormatter, IntFunction<List<Component>> postageLines,
                              Runnable onReturn) {
        super(MenuSize.Three, MailMenuTitle.create(BACKGROUND_ID, "Objets à joindre"), null);
        this.selection = selection;
        this.mailSendingService = mailSendingService;
        this.mailMessageFormatter = mailMessageFormatter;
        this.postageLines = postageLines;
        this.onReturn = onReturn;
    }

    @Override
    public void placeButtons(Player viewer) {
        int index = 0;
        for (Map.Entry<Integer, ItemStack> attachment : selection.getItemsBySlot().entrySet()) {
            int inventorySlot = attachment.getKey();
            addButton(index++, attachment.getValue().clone(), () -> {
                selection.remove(inventorySlot);
                refresh(viewer);
            });
        }
        addButton(INFORMATION_SLOT, new ItemBuilder(CustomMenuButtonItems.toItemStack(CustomMenuButton.MAIL_OPENED_ENVELOPE))
                .name("Objets joints : " + selection.size() + " / " + Mail.MAX_ATTACHMENTS, NamedTextColor.GOLD)
                .lore(new ItemLoreBuilder()
                        .append(text("Clique sur un objet de ton inventaire pour le joindre, ou pour le retirer.", NamedTextColor.GRAY))
                        .appendLines(postageLines.apply(selection.size()))
                        .get())
                .build());
        addButton(CONFIRM_SLOT, new ItemBuilder(Material.LIME_DYE)
                .name("Revenir à la lettre", NamedTextColor.GREEN)
                .build(), this::close);
    }

    /** Le menu bloque déjà les clics dans l'inventaire du joueur : ici ils choisissent un objet au lieu de le déplacer. */
    @EventHandler
    @Override
    public void onClick(InventoryClickEvent event) {
        super.onClick(event);
        if (view == null || event.getView().getTopInventory() != view.getTopInventory()
                || event.getClickedInventory() != view.getBottomInventory()) {
            return;
        }
        Optional.ofNullable(event.getCurrentItem())
                .filter(itemStack -> !itemStack.isEmpty())
                .ifPresent(itemStack -> toggle(viewer, event.getSlot(), itemStack));
    }

    private void toggle(Player viewer, int inventorySlot, ItemStack itemStack) {
        if (selection.contains(inventorySlot)) {
            selection.remove(inventorySlot);
        } else if (selection.isFull()) {
            viewer.sendMessage(mailMessageFormatter.formatRefusal(new TooManyAttachmentsException(selection.size() + 1)));
        } else if (!mailSendingService.canSend(ItemSnapshotMapper.toSnapshot(itemStack))) {
            viewer.sendMessage(mailMessageFormatter.formatRefusal(new ItemNotSendableException()));
        } else {
            selection.add(inventorySlot, itemStack);
        }
        refresh(viewer);
    }

    /** Le formulaire s'ouvre au tick suivant : pendant l'événement, le menu n'est pas encore fermé. */
    @EventHandler
    @Override
    public void onClose(InventoryCloseEvent event) {
        boolean isThisMenu = view != null && event.getInventory().equals(view.getTopInventory());
        super.onClose(event);
        if (isThisMenu && RETURNING_REASONS.contains(event.getReason())) {
            ServiceContainer.get(TaskScheduler.class).runLater(new Tick(1), onReturn);
        }
    }
}
