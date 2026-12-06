package onl.tesseract.srp.market.adapter.userside.controller.dialog;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.market.adapter.mapper.MaterialMapper;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopTradeCapacity;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.function.Consumer;

/**
 * Achat ou vente à un shop : l'item et son prix, ce qui peut s'échanger, et la quantité. Le formulaire ne propose que
 * l'opération du shop, jamais les deux.
 */
public final class ShopTradeDialog {
    private static final String QUANTITY_KEY = "quantity";
    private static final int QUANTITY_MAX_LENGTH = 5;
    /** Écart entre les deux disponibilités, sur la même ligne. */
    private static final Component COLUMN_GAP = Component.text("     ");

    private ShopTradeDialog() {
    }

    /**
     * @param initialQuantity quantité proposée
     * @param onValidate      reçoit la quantité saisie
     * @param onInvalidNumber appelé si la quantité n'est pas un nombre entier positif ou nul ; une quantité nulle est
     *                        refusée ensuite par le domaine
     */
    public static Dialog build(Shop shop, ShopTradeCapacity capacity, MarketMessageFormatter formatter, ItemQuantity initialQuantity,
                               Consumer<ItemQuantity> onValidate, Runnable onInvalidNumber) {
        boolean selling = shop.getTerms().isSelling();
        Component unitPrice = formatter.formatPrice(shop.getTerms().unitPrice()).append(Component.text(" l'unité", NamedTextColor.WHITE));
        Component availability = DialogLayout.labeled(selling ? "Stock" : "Place dans le coffre", DialogLayout.value(capacity.shopQuantity().value()))
                .append(COLUMN_GAP)
                .append(DialogLayout.labeled(selling ? "Ta place" : "Tu en as", DialogLayout.value(capacity.playerQuantity().value())));
        Component maximum;
        if (!capacity.getMaxQuantity().isZero()) {
            maximum = DialogLayout.labeled("Maximum", Component.text(capacity.getMaxQuantity().value(), NamedTextColor.GREEN));
        } else {
            String nothingLeft = selling ? "Rien à acheter pour le moment." : "Rien à vendre pour le moment.";
            maximum = Component.text(nothingLeft, NamedTextColor.RED);
        }
        ActionButton confirm = ActionButton.builder(Component.text(selling ? "Acheter" : "Vendre", NamedTextColor.GREEN))
                .tooltip(Component.text("Prix total : quantité × ").append(formatter.formatPrice(shop.getTerms().unitPrice())))
                .action(DialogAction.customClick((response, audience) -> DialogNumberReader.findNonNegative(response, QUANTITY_KEY)
                        .map(ItemQuantity::new).ifPresentOrElse(onValidate, onInvalidNumber), DialogLayout.ONE_USE))
                .build();
        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(selling
                                ? DialogLayout.title("Acheter", NamedTextColor.GREEN)
                                : DialogLayout.title("Vendre", NamedTextColor.AQUA))
                        .body(List.of(
                                DialogLayout.header(new ItemStack(MaterialMapper.toMaterial(shop.getMaterial())),
                                        formatter.formatItemName(shop.getMaterial()).color(NamedTextColor.GOLD), unitPrice),
                                DialogLayout.line(availability),
                                DialogLayout.line(maximum)))
                        .inputs(List.of(DialogLayout.field(QUANTITY_KEY, "Quantité").initial(String.valueOf(initialQuantity.value())).maxLength(QUANTITY_MAX_LENGTH).build()))
                        .build())
                .type(DialogType.confirmation(confirm, ActionButton.builder(Component.text("Annuler")).build())));
    }
}
