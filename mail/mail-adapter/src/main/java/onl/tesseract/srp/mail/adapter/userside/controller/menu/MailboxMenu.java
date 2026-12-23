package onl.tesseract.srp.mail.adapter.userside.controller.menu;

import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButton;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButtonItems;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenu;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenuEntry;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.userside.controller.message.MailMessageFormatter;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailId;
import onl.tesseract.srp.mail.domain.model.exception.MailException;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSender;
import onl.tesseract.srp.mail.domain.port.userside.MailDeletionService;
import onl.tesseract.srp.mail.domain.port.userside.MailReadingService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

import static net.kyori.adventure.text.Component.text;

/** Boîte aux lettres du joueur, qui liste son courrier du plus récent au plus ancien. */
public class MailboxMenu extends PagedMenu {
    private static final int INFORMATION_COLUMN = 4;
    private static final int CLOSE_COLUMN = 7;

    private final MailReadingService mailReadingService;
    private final MailDeletionService mailDeletionService;
    private final MailMessageFormatter mailMessageFormatter;

    public MailboxMenu(MailReadingService mailReadingService, MailDeletionService mailDeletionService,
                       MailMessageFormatter mailMessageFormatter) {
        super(text("Boîte aux lettres"), null);
        this.mailReadingService = mailReadingService;
        this.mailDeletionService = mailDeletionService;
        this.mailMessageFormatter = mailMessageFormatter;
    }

    @Override
    protected List<PagedMenuEntry> createEntries(Player viewer) {
        return mailReadingService.findMailsByRecipient(new PlayerId(viewer.getUniqueId())).stream()
                .map(mail -> new PagedMenuEntry(createMailIcon(mail), () -> openMail(viewer, mail.getId())))
                .toList();
    }

    @Override
    protected void placeButtonRow(Player viewer) {
        addButton(buttonSlot(INFORMATION_COLUMN), new ItemBuilder(CustomMenuButtonItems.toItemStack(CustomMenuButton.MENU_INFORMATION_BUTTON))
                .name("Ton courrier", NamedTextColor.GOLD)
                .lore(new ItemLoreBuilder()
                        .addField(text("Lettres"), text(getEntryCount(), NamedTextColor.WHITE))
                        .addField(text("Non lues"), text(mailReadingService.countUnread(new PlayerId(viewer.getUniqueId())),
                                NamedTextColor.WHITE))
                        .get())
                .build());
        addCloseButton(buttonSlot(CLOSE_COLUMN));
    }

    private void openMail(Player viewer, MailId mailId) {
        try {
            Mail mail = mailReadingService.read(new PlayerId(viewer.getUniqueId()), mailId);
            new MailReadMenu(mail, mailDeletionService, mailMessageFormatter, this).open(viewer);
        } catch (MailException refusal) {
            viewer.sendMessage(mailMessageFormatter.formatRefusal(refusal));
            refresh(viewer);
        }
    }

    /** Une lettre non lue brille et porte un titre doré, une lettre lue porte un titre gris. */
    private ItemStack createMailIcon(Mail mail) {
        return new ItemBuilder(getMailMaterial(mail))
                .name(mail.getSubject().value(), mail.isUnread() ? NamedTextColor.GOLD : NamedTextColor.GRAY)
                .enchanted(mail.isUnread())
                .lore(new ItemLoreBuilder()
                        .addField(text("De"), text(mailMessageFormatter.formatSender(mail.getSender()), NamedTextColor.WHITE))
                        .addField(text("Reçue le"), text(mailMessageFormatter.formatSentAt(mail.getSentAt()), NamedTextColor.WHITE))
                        .newline()
                        .action().append(text("Clique pour lire", NamedTextColor.YELLOW))
                        .get())
                .build();
    }

    /** Le courrier du serveur est un livre. La lettre d'un joueur est une feuille, puis une carte vierge une fois lue. */
    private static Material getMailMaterial(Mail mail) {
        return switch (mail.getSender()) {
            case SystemMailSender ignored -> Material.BOOK;
            case PlayerMailSender ignored -> mail.isUnread() ? Material.PAPER : Material.MAP;
        };
    }
}
