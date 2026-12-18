package onl.tesseract.srp.common.adapter.userside.menu;

import net.kyori.adventure.text.format.TextColor;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import org.bukkit.inventory.ItemStack;

public abstract class ItemAdderBiMenu extends BiMenu {

    /** Décalage de l'image de fond des bi-menus, en pixels. */
    private static final int TEXTURE_OFFSET = -8;

    public ItemAdderBiMenu(MenuSize size, String backgroundNamespaceId, String rawTitle, Menu previous, int titleOffset){
        this(size, backgroundNamespaceId, rawTitle, TexturedMenuTitle.DEFAULT_TITLE_COLOR, previous, titleOffset);
    }

    public ItemAdderBiMenu(MenuSize size, String backgroundNamespaceId, String rawTitle, TextColor titleColor,
                           Menu previous, int titleOffset) {
        super(size, TexturedMenuTitle.create(backgroundNamespaceId, rawTitle, titleColor, titleOffset, TEXTURE_OFFSET),
                previous);
    }

    protected ItemStack getCustomButtonItemStack(CustomMenuButton customMenuButton){
        return CustomMenuButtonItems.toItemStack(customMenuButton);
    }
}
