package onl.tesseract.srp.market.adapter.userside.controller.menu;

import onl.tesseract.lib.menu.Menu;

import java.util.List;
import java.util.function.IntConsumer;

/**
 * Pagination des menus en coffre de six lignes du marché : cinq lignes d'éléments, puis une ligne de boutons dont
 * les deux coins changent de page. Les autres cases de la ligne de boutons se placent avec {@link #buttonSlot(int)}.
 */
public final class MarketMenuPages {
    private static final int PAGE_SIZE = 45;
    private static final int PREVIOUS_PAGE_COLUMN = 0;
    private static final int NEXT_PAGE_COLUMN = 8;

    private MarketMenuPages() {
    }

    /** @return la case de la ligne de boutons dans cette colonne, de 0 à 8 */
    public static int buttonSlot(int column) {
        return PAGE_SIZE + column;
    }

    /**
     * Place les éléments de la page et les deux flèches.
     *
     * @param page     page demandée, à partir de 0 ; ramenée à la dernière si les éléments ont diminué
     * @param showPage affiche une autre page du menu
     * @return la page affichée
     */
    public static int place(Menu menu, List<MarketMenuEntry> entries, int page, IntConsumer showPage) {
        int pageCount = Math.max(1, Math.ceilDiv(entries.size(), PAGE_SIZE));
        int shownPage = Math.clamp(page, 0, pageCount - 1);
        int start = shownPage * PAGE_SIZE;
        for (int index = start; index < Math.min(start + PAGE_SIZE, entries.size()); index++) {
            MarketMenuEntry entry = entries.get(index);
            menu.addButton(index - start, entry.icon(), event -> entry.onClick().accept(event.getClick()));
        }
        menu.addButton(buttonSlot(PREVIOUS_PAGE_COLUMN), MarketMenuIcons.createPageIcon(false, shownPage, pageCount), () -> {
            if (shownPage > 0) {
                showPage.accept(shownPage - 1);
            }
        });
        menu.addButton(buttonSlot(NEXT_PAGE_COLUMN), MarketMenuIcons.createPageIcon(true, shownPage, pageCount), () -> {
            if (shownPage < pageCount - 1) {
                showPage.accept(shownPage + 1);
            }
        });
        return shownPage;
    }
}
