package onl.tesseract.srp.player.adapter.userside.controller.message;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import static net.kyori.adventure.text.Component.text;

/** Messages de la boîte aux lettres affichés au joueur. */
@org.springframework.stereotype.Component
public class MailboxMessageFormatter {
    private static final String COMMAND = "/mailbox";
    private static final Component PREFIX = Component.empty().color(NamedTextColor.GRAY)
            .append(text("[", NamedTextColor.GOLD, TextDecoration.BOLD))
            .append(text("Courrier", NamedTextColor.YELLOW))
            .append(text("] ", NamedTextColor.GOLD, TextDecoration.BOLD));

    public Component formatWaitingItems(int itemCount) {
        return PREFIX.append(text(itemCount > 1 ? itemCount + " objets t'attendent" : "Un objet t'attend", NamedTextColor.YELLOW))
                .append(text(" dans ta boîte aux lettres : ", NamedTextColor.YELLOW))
                .append(text(COMMAND, NamedTextColor.GOLD).clickEvent(ClickEvent.runCommand(COMMAND)));
    }

    public Component formatItemRetrieved(Component itemName) {
        return PREFIX.append(text("Récupéré : ", NamedTextColor.GREEN)).append(itemName);
    }

    public Component formatItemsRetrieved(int retrievedCount, int remainingCount) {
        Component retrieved = PREFIX.append(text("Objets récupérés : " + retrievedCount + ".", NamedTextColor.GREEN));
        return remainingCount == 0
                ? retrieved
                : retrieved.append(text(" Ton inventaire est plein, il en reste " + remainingCount + ".", NamedTextColor.YELLOW));
    }

    public Component formatInventoryFull() {
        return PREFIX.append(text("Ton inventaire n'a pas assez de place.", NamedTextColor.RED));
    }

    public Component formatItemNotFound() {
        return PREFIX.append(text("Cet objet n'est plus dans ta boîte aux lettres.", NamedTextColor.RED));
    }
}
