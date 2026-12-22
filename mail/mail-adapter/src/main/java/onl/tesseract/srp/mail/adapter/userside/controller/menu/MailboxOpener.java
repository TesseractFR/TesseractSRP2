package onl.tesseract.srp.mail.adapter.userside.controller.menu;

import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

/** Ouvre la boîte aux lettres d'un joueur. {@code /courrier} et le clic sur le meuble passent par ici, pour se comporter pareil. */
@Component
public class MailboxOpener {

    /** Ouvre au joueur sa propre boîte, comme s'il cliquait sur celle de son campement. */
    public void openOwnMailbox(Player owner) {
        new MailboxMenu().open(owner);
    }
}
