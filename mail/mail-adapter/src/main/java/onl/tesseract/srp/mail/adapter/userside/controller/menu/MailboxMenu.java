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
import onl.tesseract.srp.mail.domain.port.userside.MailAttachmentClaimService;
import onl.tesseract.srp.mail.domain.port.userside.MailDeletionService;
import onl.tesseract.srp.mail.domain.port.userside.MailExpirationService;
import onl.tesseract.srp.mail.domain.port.userside.MailReadingService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

import static net.kyori.adventure.text.Component.text;

/** Boîte aux lettres du joueur, qui liste son courrier du plus récent au plus ancien. */
public class MailboxMenu extends PagedMenu {
    private static final String BACKGROUND_ID = "tesseract:mailbox_menu";
    private static final int CLAIM_ALL_COLUMN = 2;
    private static final int INFORMATION_COLUMN = 4;
    private static final int CLOSE_COLUMN = 7;

    private final MailReadingService mailReadingService;
    private final MailDeletionService mailDeletionService;
    private final MailAttachmentClaimService mailAttachmentClaimService;
    private final MailExpirationService mailExpirationService;
    private final MailMessageFormatter mailMessageFormatter;

    public MailboxMenu(MailReadingService mailReadingService, MailDeletionService mailDeletionService,
                       MailAttachmentClaimService mailAttachmentClaimService, MailExpirationService mailExpirationService,
                       MailMessageFormatter mailMessageFormatter) {
        super(MailMenuTitle.create(BACKGROUND_ID, "Boîte aux lettres"), null);
        this.mailReadingService = mailReadingService;
        this.mailDeletionService = mailDeletionService;
        this.mailAttachmentClaimService = mailAttachmentClaimService;
        this.mailExpirationService = mailExpirationService;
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
        placeClaimAllButton(viewer);
    }

    /** Le bouton n'apparaît que s'il y a des objets à récupérer. */
    private void placeClaimAllButton(Player viewer) {
        int attachmentCount = mailReadingService.countUnclaimedAttachments(new PlayerId(viewer.getUniqueId()));
        if (attachmentCount == 0) {
            return;
        }
        addButton(buttonSlot(CLAIM_ALL_COLUMN), new ItemBuilder(Material.HOPPER)
                .name("Tout récupérer", NamedTextColor.GREEN)
                .lore(new ItemLoreBuilder()
                        .addField(text("Objets dans tes lettres"), text(attachmentCount, NamedTextColor.WHITE))
                        .get())
                .build(), () -> claimAll(viewer));
    }

    private void claimAll(Player viewer) {
        PlayerId player = new PlayerId(viewer.getUniqueId());
        int claimedCount = mailAttachmentClaimService.claimAll(player);
        viewer.sendMessage(mailMessageFormatter.formatClaimedItems(claimedCount, mailReadingService.countUnclaimedAttachments(player)));
        refresh(viewer);
    }

    private void openMail(Player viewer, MailId mailId) {
        try {
            Mail mail = mailReadingService.read(new PlayerId(viewer.getUniqueId()), mailId);
            new MailReadMenu(mail, mailExpirationService.getExpirationDate(mail), mailDeletionService, mailAttachmentClaimService,
                    mailMessageFormatter, this).open(viewer);
        } catch (MailException refusal) {
            viewer.sendMessage(mailMessageFormatter.formatRefusal(refusal));
            refresh(viewer);
        }
    }

    /** Une lettre non lue est une enveloppe fermée au titre doré, une lettre lue une enveloppe ouverte au titre gris. */
    private ItemStack createMailIcon(Mail mail) {
        return new ItemBuilder(CustomMenuButtonItems.toItemStack(mail.isUnread()
                ? CustomMenuButton.MAIL_CLOSED_ENVELOPE : CustomMenuButton.MAIL_OPENED_ENVELOPE))
                .name(mail.getSubject().value(), mail.isUnread() ? NamedTextColor.GOLD : NamedTextColor.GRAY)
                .lore(new ItemLoreBuilder()
                        .addField(text("De"), text(mailMessageFormatter.formatSender(mail.getSender()), NamedTextColor.WHITE))
                        .addField(text("Reçue le"), text(mailMessageFormatter.formatSentAt(mail.getSentAt()), NamedTextColor.WHITE))
                        .addField(text("Objets"), text(mail.getAttachments().size(), NamedTextColor.WHITE))
                        .newline()
                        .action().append(text("Clique pour lire", NamedTextColor.YELLOW))
                        .get())
                .build();
    }
}
