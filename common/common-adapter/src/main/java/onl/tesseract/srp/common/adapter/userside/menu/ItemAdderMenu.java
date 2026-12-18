package onl.tesseract.srp.common.adapter.userside.menu;

import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import org.bukkit.inventory.ItemStack;

public abstract class ItemAdderMenu extends Menu {

    /** Décalage par défaut du texte du titre, en pixels. */
    private static final int DEFAULT_TITLE_OFFSET = 10;

    public ItemAdderMenu(MenuSize size, String backgroundNamespaceId, String rawTitle, Menu previous, int textureOffset){
        super(size, TexturedMenuTitle.create(backgroundNamespaceId, rawTitle, TexturedMenuTitle.DEFAULT_TITLE_COLOR,
                DEFAULT_TITLE_OFFSET, textureOffset), previous);
    }

    protected ItemStack getCustomButtonItemStack(CustomMenuButton customMenuButton){
        return CustomMenuButtonItems.toItemStack(customMenuButton);
    }
}
