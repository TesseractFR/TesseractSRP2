package onl.tesseract.srp.player.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButton;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButtonItems;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenu;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenuEntry;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.adapter.mapper.SerializedItemMapper;
import onl.tesseract.srp.player.adapter.userside.controller.message.MailboxMessageFormatter;
import onl.tesseract.srp.player.domain.model.exception.MailboxItemNotFoundException;
import onl.tesseract.srp.player.domain.model.exception.NotEnoughInventorySpaceException;
import onl.tesseract.srp.player.domain.model.mailbox.MailboxItem;
import onl.tesseract.srp.player.domain.port.userside.MailboxRetrievalService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static net.kyori.adventure.text.Component.text;

/** Boîte aux lettres du joueur : un clic récupère un objet, un bouton récupère tout ce qui rentre. */
public class MailboxMenu extends PagedMenu {
    private static final int INFORMATION_COLUMN = 3;
    private static final int RETRIEVE_ALL_COLUMN = 5;

    private final MailboxRetrievalService mailboxRetrievalService;
    private final MailboxMessageFormatter mailboxMessageFormatter;

    public MailboxMenu(MailboxRetrievalService mailboxRetrievalService, MailboxMessageFormatter mailboxMessageFormatter) {
        super(text("Boîte aux lettres"), null);
        this.mailboxRetrievalService = mailboxRetrievalService;
        this.mailboxMessageFormatter = mailboxMessageFormatter;
    }

    @Override
    protected List<PagedMenuEntry> createEntries(Player viewer) {
        return mailboxRetrievalService.findItemsByOwner(new PlayerId(viewer.getUniqueId())).stream()
                .map(mailboxItem -> createEntry(viewer, mailboxItem))
                .toList();
    }

    @Override
    protected void placeButtonRow(Player viewer) {
        addButton(buttonSlot(INFORMATION_COLUMN), createButtonIcon(
                CustomMenuButtonItems.toItemStack(CustomMenuButton.MENU_INFORMATION_BUTTON), "Informations",
                new ItemLoreBuilder()
                        .bullet().append(text("Les objets que tu n'as pas pu recevoir t'attendent ici", NamedTextColor.GRAY)).newline()
                        .bullet().append(text("Récupère-les quand tu veux", NamedTextColor.GRAY)).newline()
                        .newline()
                        .addField(text("À récupérer"), text(getEntryCount(), NamedTextColor.WHITE))
                        .get()));
        addButton(buttonSlot(RETRIEVE_ALL_COLUMN), createButtonIcon(new ItemStack(Material.HOPPER), "Tout récupérer",
                new ItemLoreBuilder()
                        .append(text("Ce qui ne rentre pas dans ton inventaire reste ici", NamedTextColor.GRAY))
                        .newline(2)
                        .action().append(text("Clique pour tout récupérer", NamedTextColor.YELLOW)).newline()
                        .get()), () -> retrieveAll(viewer));
    }

    private PagedMenuEntry createEntry(Player viewer, MailboxItem mailboxItem) {
        ItemStack stack = SerializedItemMapper.toItemStack(mailboxItem.item());
        return new PagedMenuEntry(createItemIcon(stack), () -> retrieve(viewer, mailboxItem, stack.effectiveName()));
    }

    private void retrieve(Player viewer, MailboxItem mailboxItem, Component itemName) {
        try {
            mailboxRetrievalService.retrieve(mailboxItem.id());
            viewer.sendMessage(mailboxMessageFormatter.formatItemRetrieved(itemName));
        } catch (NotEnoughInventorySpaceException inventoryFull) {
            viewer.sendMessage(mailboxMessageFormatter.formatInventoryFull());
        } catch (MailboxItemNotFoundException itemNotFound) {
            viewer.sendMessage(mailboxMessageFormatter.formatItemNotFound());
        }
        refresh(viewer);
    }

    private void retrieveAll(Player viewer) {
        PlayerId playerId = new PlayerId(viewer.getUniqueId());
        int retrievedCount = mailboxRetrievalService.retrieveAll(playerId);
        viewer.sendMessage(mailboxMessageFormatter.formatItemsRetrieved(retrievedCount, mailboxRetrievalService.countItems(playerId)));
        refresh(viewer);
    }

    /** L'icône est l'objet lui-même, avec l'action du clic ajoutée sous sa description. */
    private static ItemStack createItemIcon(ItemStack stack) {
        ItemStack icon = stack.clone();
        icon.editMeta(meta -> {
            List<Component> lore = new ArrayList<>(Optional.ofNullable(meta.lore()).orElse(List.of()));
            lore.addAll(withoutItalic(new ItemLoreBuilder().newline()
                    .action().append(text("Clique pour récupérer", NamedTextColor.YELLOW)).newline().get()));
            meta.lore(lore);
        });
        return icon;
    }

    private static ItemStack createButtonIcon(ItemStack base, String name, List<Component> lore) {
        ItemStack icon = base.clone();
        icon.editMeta(meta -> {
            meta.displayName(text(name, NamedTextColor.GOLD).decoration(TextDecoration.ITALIC, false));
            meta.lore(withoutItalic(lore));
        });
        return icon;
    }

    private static List<Component> withoutItalic(List<Component> lore) {
        return lore.stream().map(line -> line.decoration(TextDecoration.ITALIC, false)).toList();
    }
}
