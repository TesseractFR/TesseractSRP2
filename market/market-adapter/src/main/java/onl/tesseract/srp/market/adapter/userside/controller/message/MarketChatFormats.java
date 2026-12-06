package onl.tesseract.srp.market.adapter.userside.controller.message;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

/** Préfixes des messages du marché dans le chat. */
public final class MarketChatFormats {
    /** Préfixe des messages d'information des shops, en gris : les valeurs importantes sont mises en couleur dans le message. */
    public static final Component SHOP_CHAT_FORMAT = Component.empty().color(NamedTextColor.GRAY)
            .append(Component.empty()
                    .append(Component.text("[", NamedTextColor.GOLD, TextDecoration.BOLD))
                    .append(Component.text("Shop", NamedTextColor.YELLOW))
                    .append(Component.text("] ", NamedTextColor.GOLD, TextDecoration.BOLD)));
    public static final Component SHOP_CHAT_ERROR = SHOP_CHAT_FORMAT.color(NamedTextColor.RED);
    public static final Component SHOP_CHAT_SUCCESS = SHOP_CHAT_FORMAT.color(NamedTextColor.GREEN);

    private MarketChatFormats() {
    }
}
