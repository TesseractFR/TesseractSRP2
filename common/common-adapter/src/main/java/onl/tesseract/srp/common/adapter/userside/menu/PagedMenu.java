package onl.tesseract.srp.common.adapter.userside.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

import static net.kyori.adventure.text.Component.text;

/**
 * Menu en coffre de six lignes qui pagine une liste d'éléments : cinq lignes d'éléments, puis une ligne de boutons dont
 * les deux coins changent de page.
 * <p>
 * Les éléments sont lus à l'ouverture du menu et à chaque {@link #refresh(Player)} ; changer de page ne fait que replacer
 * les éléments déjà lus, sans relire les données ni reposer la ligne de boutons.
 * <p>
 * Aucun item ne se déplace tant que le menu est ouvert, pas même dans l'inventaire du joueur : un item déposé dans le
 * menu serait perdu à la fermeture.
 */
public abstract class PagedMenu extends Menu {
    private static final int PAGE_SIZE = 45;
    private static final int PREVIOUS_PAGE_COLUMN = 0;
    private static final int NEXT_PAGE_COLUMN = 8;

    private List<PagedMenuEntry> entries = List.of();
    private int page;

    protected PagedMenu(Component title, Menu previous) {
        super(MenuSize.Six, title, previous);
    }

    /** @return les éléments à paginer, dans l'ordre d'affichage */
    protected abstract List<PagedMenuEntry> createEntries(Player viewer);

    /**
     * Place les boutons de la ligne du bas, entre les deux flèches, avec {@link #buttonSlot(int)}. Appelé après
     * {@link #createEntries(Player)} : {@link #getEntryCount()} est déjà à jour.
     */
    protected abstract void placeButtonRow(Player viewer);

    @Override
    public final void placeButtons(Player viewer) {
        entries = createEntries(viewer);
        placeButtonRow(viewer);
        showPage(page);
    }

    @EventHandler
    @Override
    public void onClick(InventoryClickEvent event) {
        cancelIfOpen(event);
        super.onClick(event);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        cancelIfOpen(event);
    }

    /** Annule l'action si elle a lieu dans ce menu, et non dans celui d'un autre joueur. */
    private void cancelIfOpen(InventoryInteractEvent event) {
        if (view != null && event.getInventory().equals(view.getTopInventory())) {
            event.setCancelled(true);
        }
    }

    /** @return la case de la ligne de boutons dans cette colonne, de 1 à 7 (les coins portent les flèches) */
    protected static int buttonSlot(int column) {
        return PAGE_SIZE + column;
    }

    /** @return le nombre d'éléments lus, toutes pages confondues */
    protected int getEntryCount() {
        return entries.size();
    }

    /** Affiche la page demandée, ramenée à la dernière si les éléments ont diminué. */
    private void showPage(int requestedPage) {
        int pageCount = Math.max(1, Math.ceilDiv(entries.size(), PAGE_SIZE));
        page = Math.clamp(requestedPage, 0, pageCount - 1);
        int start = page * PAGE_SIZE;
        for (int slot = 0; slot < PAGE_SIZE; slot++) {
            if (start + slot < entries.size()) {
                PagedMenuEntry entry = entries.get(start + slot);
                addButton(slot, entry.icon(), entry.onClick());
            } else {
                removeButton(slot);
            }
        }
        addButton(buttonSlot(PREVIOUS_PAGE_COLUMN), createPageIcon(false, pageCount), () -> {
            if (page > 0) {
                showPage(page - 1);
            }
        });
        addButton(buttonSlot(NEXT_PAGE_COLUMN), createPageIcon(true, pageCount), () -> {
            if (page < pageCount - 1) {
                showPage(page + 1);
            }
        });
    }

    /** Vide une case d'éléments qui n'a rien à afficher sur cette page. */
    private void removeButton(int slot) {
        getButtons().remove(slot);
        if (view != null) {
            view.getTopInventory().setItem(slot, null);
        }
    }

    private ItemStack createPageIcon(boolean next, int pageCount) {
        ItemStack icon = CustomMenuButtonItems.toItemStack(next ? CustomMenuButton.MENU_RIGHT_ARROW_BUTTON
                : CustomMenuButton.MENU_LEFT_ARROW_BUTTON).clone();
        List<Component> lore = new ItemLoreBuilder()
                .addField(text("Page"), text((page + 1) + " / " + pageCount, NamedTextColor.WHITE))
                .newline()
                .action().append(text("Clique pour changer de page", NamedTextColor.YELLOW)).newline()
                .get();
        icon.editMeta(meta -> {
            meta.displayName(text(next ? "Page suivante" : "Page précédente", NamedTextColor.GOLD)
                    .decoration(TextDecoration.ITALIC, false));
            meta.lore(lore.stream().map(line -> line.decoration(TextDecoration.ITALIC, false)).toList());
        });
        return icon;
    }
}
