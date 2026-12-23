package onl.tesseract.srp.mail.adapter.userside.controller.menu;

import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButton;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButtonItems;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.mapper.ItemSnapshotMapper;
import onl.tesseract.srp.mail.adapter.userside.controller.message.MailMessageFormatter;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.attachment.MailAttachment;
import onl.tesseract.srp.mail.domain.model.attachment.MailAttachmentId;
import onl.tesseract.srp.mail.domain.model.exception.MailException;
import onl.tesseract.srp.mail.domain.port.userside.MailAttachmentClaimService;
import onl.tesseract.srp.mail.domain.port.userside.MailDeletionService;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.time.Instant;

import static net.kyori.adventure.text.Component.text;

/** Lettre ouverte : son expéditeur, sa date, son texte, puis une ligne d'objets à récupérer si elle en porte. */
public class MailReadMenu extends Menu {
    private static final String BACKGROUND_ID = "tesseract:mail_read_menu";
    private static final String ATTACHMENTS_BACKGROUND_ID = "tesseract:mail_read_attachments_menu";
    private static final int LETTER_SLOT = 13;
    private static final int FIRST_ATTACHMENT_SLOT = 18;
    /** Colonnes des boutons sur la dernière ligne, qui dépend de la présence d'objets. */
    private static final int DELETE_COLUMN = 4;
    private static final int CLAIM_ALL_COLUMN = 6;
    private static final int COLUMN_COUNT = 9;

    private final Instant expirationDate;
    private final MailDeletionService mailDeletionService;
    private final MailAttachmentClaimService mailAttachmentClaimService;
    private final MailMessageFormatter mailMessageFormatter;
    private Mail mail;

    /** @param expirationDate moment où la lettre sera supprimée avec les objets qu'elle porte encore */
    public MailReadMenu(Mail mail, Instant expirationDate, MailDeletionService mailDeletionService,
                        MailAttachmentClaimService mailAttachmentClaimService, MailMessageFormatter mailMessageFormatter,
                        MailboxMenu mailboxMenu) {
        super(mail.hasUnclaimedAttachments() ? MenuSize.Four : MenuSize.Three,
                MailMenuTitle.create(mail.hasUnclaimedAttachments() ? ATTACHMENTS_BACKGROUND_ID : BACKGROUND_ID, "Lettre"),
                mailboxMenu);
        this.mail = mail;
        this.expirationDate = expirationDate;
        this.mailDeletionService = mailDeletionService;
        this.mailAttachmentClaimService = mailAttachmentClaimService;
        this.mailMessageFormatter = mailMessageFormatter;
    }

    @Override
    public void placeButtons(Player viewer) {
        addButton(LETTER_SLOT, new ItemBuilder(CustomMenuButtonItems.toItemStack(CustomMenuButton.MAIL_OPENED_ENVELOPE))
                .name(mail.getSubject().value(), NamedTextColor.GOLD)
                .lore(createLetterLore().get())
                .build());
        addButton(lastRowSlot(DELETE_COLUMN), new ItemBuilder(Material.BARRIER)
                .name("Supprimer la lettre", NamedTextColor.RED)
                .build(), () -> deleteMail(viewer));
        addBackButton();
        addCloseButton();
        if (mail.hasUnclaimedAttachments()) {
            placeAttachments(viewer);
        }
    }

    private ItemLoreBuilder createLetterLore() {
        ItemLoreBuilder lore = new ItemLoreBuilder()
                .addField(text("De"), text(mailMessageFormatter.formatSender(mail.getSender()), NamedTextColor.WHITE))
                .addField(text("Reçue le"), text(mailMessageFormatter.formatSentAt(mail.getSentAt()), NamedTextColor.WHITE))
                .addField(text("Expire le"), text(mailMessageFormatter.formatExpirationDate(expirationDate), NamedTextColor.WHITE));
        if (mail.hasUnclaimedAttachments()) {
            lore.append(text("Les objets non récupérés seront détruits à cette date.", NamedTextColor.RED)).newline();
        }
        return lore.newline().append(text(mailMessageFormatter.formatBody(mail.getBody()), NamedTextColor.WHITE));
    }

    /** Les objets s'affichent tels quels : leur description est celle que le joueur verra dans son inventaire. */
    private void placeAttachments(Player viewer) {
        int slot = FIRST_ATTACHMENT_SLOT;
        for (MailAttachment attachment : mail.getAttachments()) {
            addButton(slot++, ItemSnapshotMapper.toItemStack(attachment.item()), () -> claim(viewer, attachment.id()));
        }
        addButton(lastRowSlot(CLAIM_ALL_COLUMN), new ItemBuilder(Material.HOPPER)
                .name("Tout récupérer", NamedTextColor.GREEN)
                .lore(new ItemLoreBuilder()
                        .append(text("Tu peux aussi cliquer sur un objet pour ne récupérer que lui.", NamedTextColor.GRAY))
                        .get())
                .build(), () -> claimAll(viewer));
    }

    private int lastRowSlot(int column) {
        return getSize() - COLUMN_COUNT + column;
    }

    private void claim(Player viewer, MailAttachmentId attachmentId) {
        try {
            mail = mailAttachmentClaimService.claim(new PlayerId(viewer.getUniqueId()), mail.getId(), attachmentId);
            refresh(viewer);
        } catch (MailException refusal) {
            viewer.sendMessage(mailMessageFormatter.formatRefusal(refusal));
        }
    }

    private void claimAll(Player viewer) {
        int attachmentCount = mail.getAttachments().size();
        try {
            mail = mailAttachmentClaimService.claimAll(new PlayerId(viewer.getUniqueId()), mail.getId());
            int remainingCount = mail.getAttachments().size();
            viewer.sendMessage(mailMessageFormatter.formatClaimedItems(attachmentCount - remainingCount, remainingCount));
            refresh(viewer);
        } catch (MailException refusal) {
            viewer.sendMessage(mailMessageFormatter.formatRefusal(refusal));
        }
    }

    /** Après un refus, la lettre reste ouverte : le joueur doit souvent d'abord récupérer ses objets. */
    private void deleteMail(Player viewer) {
        try {
            mailDeletionService.delete(new PlayerId(viewer.getUniqueId()), mail.getId());
            getPrevious().open(viewer);
        } catch (MailException refusal) {
            viewer.sendMessage(mailMessageFormatter.formatRefusal(refusal));
        }
    }
}
