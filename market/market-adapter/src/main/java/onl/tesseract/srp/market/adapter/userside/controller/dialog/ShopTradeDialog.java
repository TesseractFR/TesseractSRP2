package onl.tesseract.srp.market.adapter.userside.controller.dialog;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.srp.common.adapter.userside.dialog.DialogLayout;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.market.adapter.mapper.MaterialMapper;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopTradeCapacity;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.function.Consumer;

/**
 * Achat ou vente à un shop : l'item et son prix, jusqu'où l'échange peut aller, et la quantité choisie au curseur. Le
 * formulaire ne propose que l'opération du shop, jamais les deux.
 */
public final class ShopTradeDialog {
    private static final String QUANTITY_KEY = "quantity";
    private static final ItemQuantity ONE_ITEM = new ItemQuantity(1);

    private ShopTradeDialog() {
    }

    /**
     * Sans rien à échanger, le formulaire dit pourquoi et n'a qu'un bouton pour fermer. Pour un seul item, il n'a pas de
     * curseur : la quantité est forcément 1.
     *
     * @param initialQuantity quantité proposée sur le curseur
     * @param onValidate      reçoit la quantité choisie
     */
    public static Dialog build(Shop shop, ShopTradeCapacity capacity, MarketMessageFormatter formatter, ItemQuantity initialQuantity,
                               Consumer<ItemQuantity> onValidate) {
        boolean selling = shop.getTerms().isSelling();
        ItemQuantity maxQuantity = capacity.getMaxQuantity();
        Component unitPrice = formatter.formatPrice(shop.getTerms().unitPrice()).append(Component.text(" l'unité", NamedTextColor.WHITE));
        Component limit = maxQuantity.isZero()
                ? Component.text(formatNothingLeft(selling, capacity), NamedTextColor.RED)
                : Component.text("Jusqu'à ", NamedTextColor.GRAY)
                        .append(DialogLayout.value(maxQuantity.value()))
                        .append(Component.text(" (" + formatLimitReason(selling, capacity) + ")", NamedTextColor.DARK_GRAY));
        DialogBase.Builder base = DialogBase.builder(selling
                        ? DialogLayout.title("Acheter", NamedTextColor.GREEN)
                        : DialogLayout.title("Vendre", NamedTextColor.AQUA))
                .body(DialogLayout.body(new ItemStack(MaterialMapper.toMaterial(shop.getMaterial())),
                        formatter.formatItemName(shop.getMaterial()).color(NamedTextColor.GOLD), unitPrice, limit));
        if (maxQuantity.isZero()) {
            return Dialog.create(factory -> factory.empty().base(base.build())
                    .type(DialogType.notice(ActionButton.builder(Component.text("Fermer")).build())));
        }
        if (maxQuantity.value() > 1) {
            base.inputs(List.of(DialogInput.numberRange(QUANTITY_KEY, Component.text("Quantité", NamedTextColor.WHITE),
                            1, maxQuantity.value())
                    .step(1f)
                    .initial((float) initialQuantity.value())
                    .labelFormat("%s : %s")
                    .width(DialogLayout.WIDTH)
                    .build()));
        }
        ActionButton confirm = ActionButton.builder(Component.text(selling ? "Acheter" : "Vendre", NamedTextColor.GREEN))
                .tooltip(Component.text("Prix total : quantité × ").append(formatter.formatPrice(shop.getTerms().unitPrice())))
                .action(DialogAction.customClick((response, audience) -> onValidate.accept(maxQuantity.value() > 1
                        ? new ItemQuantity(Math.round(response.getFloat(QUANTITY_KEY)))
                        : ONE_ITEM), DialogLayout.ONE_USE))
                .build();
        return Dialog.create(factory -> factory.empty().base(base.build())
                .type(DialogType.confirmation(confirm, ActionButton.builder(Component.text("Annuler")).build())));
    }

    /** @return ce qui borne l'échange : le shop, ou le joueur */
    private static String formatLimitReason(boolean selling, ShopTradeCapacity capacity) {
        boolean limitedByShop = capacity.shopQuantity().value() <= capacity.playerQuantity().value();
        if (selling) {
            return limitedByShop ? "stock du shop" : "place dans ton inventaire";
        }
        return limitedByShop ? "place dans le coffre du shop" : "ce que tu as";
    }

    /** @return pourquoi rien ne peut s'échanger */
    private static String formatNothingLeft(boolean selling, ShopTradeCapacity capacity) {
        boolean blockedByShop = capacity.shopQuantity().isZero();
        if (selling) {
            return blockedByShop ? "Le shop est vide pour le moment." : "Ton inventaire est plein.";
        }
        return blockedByShop ? "Le coffre du shop est plein pour le moment." : "Tu n'en as pas à vendre.";
    }
}
