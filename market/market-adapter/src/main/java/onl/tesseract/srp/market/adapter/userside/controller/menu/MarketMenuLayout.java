package onl.tesseract.srp.market.adapter.userside.controller.menu;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import xyz.xenondevs.invui.gui.Markers;
import xyz.xenondevs.invui.gui.PagedGui;
import xyz.xenondevs.invui.item.BoundItem;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemBuilder;
import xyz.xenondevs.invui.item.ItemWrapper;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Mise en page InvUI de l'hôtel des ventes : seule sa fenêtre d'enclume, qui filtre les annonces à chaque lettre
 * tapée, a besoin d'InvUI ; les autres menus du marché utilisent la bibliothèque de menus du projet.
 * Dans la ligne de boutons, {@code <} et {@code >} changent de page et {@code .} est une case vide.
 */
public final class MarketMenuLayout {
    private static final String CONTENT_ROW = "x x x x x x x x x";
    /** Fond invisible des cases sans bouton : la texture du menu les dessine, une vitre grise s'y verrait. */
    private static final ItemStack FILLER = new ItemBuilder(Material.BARRIER)
            .hideTooltip(true)
            .set(DataComponentTypes.ITEM_MODEL, Key.key("air"))
            .get();

    private MarketMenuLayout() {
    }

    /**
     * @param contentRows nombre de lignes de contenu au-dessus de la ligne de boutons
     * @param buttonRow   les neuf cases de la ligne du bas, par exemple {@code "< i . m s b . c >"}
     * @param buttons     les boutons de la ligne du bas, par caractère
     * @param content     les éléments paginés
     */
    public static PagedGui<Item> createPagedGui(int contentRows, String buttonRow, Map<Character, Item> buttons, List<Item> content) {
        String[] structure = new String[contentRows + 1];
        Arrays.fill(structure, 0, contentRows, CONTENT_ROW);
        structure[contentRows] = buttonRow;
        PagedGui.Builder<Item> builder = PagedGui.itemsBuilder()
                .setStructure(structure)
                .addIngredient('x', Markers.CONTENT_LIST_SLOT_HORIZONTAL)
                .addIngredient('.', FILLER)
                .addIngredient('<', createPageButton(false))
                .addIngredient('>', createPageButton(true));
        buttons.forEach(builder::addIngredient);
        return builder.setContent(content).build();
    }

    /** @return un élément de menu qui exécute {@code onClick} pour le joueur qui clique */
    public static Item createButton(ItemStack icon, Consumer<Player> onClick) {
        return Item.builder()
                .setItemProvider(icon)
                .addClickHandler(click -> onClick.accept(click.player()))
                .build();
    }

    /** @return le « i » bleu des menus du projet, sans action */
    public static Item createInformationButton(List<Component> lore) {
        return Item.simple(MarketMenuIcons.createInformationIcon(lore));
    }

    private static Item createPageButton(boolean next) {
        return BoundItem.pagedBuilder()
                .setItemProvider((player, gui) -> new ItemWrapper(
                        MarketMenuIcons.createPageIcon(next, gui.getPage(), Math.max(1, gui.getPageCount()))))
                .addClickHandler((item, gui, click) -> gui.setPage(gui.getPage() + (next ? 1 : -1)))
                .build();
    }
}
