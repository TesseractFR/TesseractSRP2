package onl.tesseract.srp.mail.adapter.userside.controller.menu;

import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.srp.mail.adapter.userside.controller.message.MailMessageFormatter;
import onl.tesseract.srp.mail.domain.model.Mail;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import static net.kyori.adventure.text.Component.text;

/** Lettre ouverte : son expéditeur, sa date et son texte. */
public class MailReadMenu extends Menu {
    private static final int LETTER_SLOT = 13;

    private final Mail mail;
    private final MailMessageFormatter mailMessageFormatter;

    public MailReadMenu(Mail mail, MailMessageFormatter mailMessageFormatter, MailboxMenu mailboxMenu) {
        super(MenuSize.Three, text("Lettre"), mailboxMenu);
        this.mail = mail;
        this.mailMessageFormatter = mailMessageFormatter;
    }

    @Override
    public void placeButtons(Player viewer) {
        addButton(LETTER_SLOT, new ItemBuilder(Material.PAPER)
                .name(mail.getSubject().value(), NamedTextColor.GOLD)
                .lore(new ItemLoreBuilder()
                        .addField(text("De"), text(mailMessageFormatter.formatSender(mail.getSender()), NamedTextColor.WHITE))
                        .addField(text("Reçue le"), text(mailMessageFormatter.formatSentAt(mail.getSentAt()), NamedTextColor.WHITE))
                        .newline()
                        .append(text(mailMessageFormatter.formatBody(mail.getBody()), NamedTextColor.WHITE))
                        .get())
                .build());
        addCloseButton();
    }
}
