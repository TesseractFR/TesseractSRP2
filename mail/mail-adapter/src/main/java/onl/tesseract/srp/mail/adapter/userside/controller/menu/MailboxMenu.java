package onl.tesseract.srp.mail.adapter.userside.controller.menu;

import onl.tesseract.srp.common.adapter.userside.menu.PagedMenu;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenuEntry;
import org.bukkit.entity.Player;

import java.util.List;

import static net.kyori.adventure.text.Component.text;

/** Boîte aux lettres du joueur, qui liste son courrier. */
public class MailboxMenu extends PagedMenu {

    public MailboxMenu() {
        super(text("Boîte aux lettres"), null);
    }

    @Override
    protected List<PagedMenuEntry> createEntries(Player viewer) {
        return List.of();
    }

    @Override
    protected void placeButtonRow(Player viewer) {
        addCloseButton(buttonSlot(7));
    }
}
