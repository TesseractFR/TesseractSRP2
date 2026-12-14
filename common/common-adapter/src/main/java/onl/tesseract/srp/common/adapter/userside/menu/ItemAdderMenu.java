package onl.tesseract.srp.common.adapter.userside.menu;

import dev.lone.itemsadder.api.FontImages.FontImageWrapper;
import lombok.extern.slf4j.Slf4j;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import org.bukkit.inventory.ItemStack;

@Slf4j
public abstract class ItemAdderMenu extends Menu {

    public ItemAdderMenu(MenuSize size, String backgroundNamespaceId, String rawTitle, Menu previous, int textureOffset){
        super(size,createTitle(backgroundNamespaceId,rawTitle,textureOffset),previous);
    }

    private static Component createTitle(String backgroundNamespaceId, String rawTitle, int textureOffset){
        try {
            FontImageWrapper background = new FontImageWrapper(backgroundNamespaceId);
            return Component.empty()
                    .append(Component.text(background.applyPixelsOffset(textureOffset), NamedTextColor.WHITE))
                    .append(Component.text(FontImageWrapper.applyPixelsOffsetToString(rawTitle, 10 - textureOffset - background.getWidth())));
        } catch (IllegalArgumentException e) {
            log.warn("Menu opened without background: {}", e.getMessage());
            return Component.text(rawTitle);
        }
    }

    protected ItemStack getCustomButtonItemStack(CustomMenuButton customMenuButton){
        return CustomMenuButtonItems.toItemStack(customMenuButton);
    }
}
