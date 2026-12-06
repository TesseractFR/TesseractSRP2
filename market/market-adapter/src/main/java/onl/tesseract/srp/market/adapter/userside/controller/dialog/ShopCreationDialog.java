package onl.tesseract.srp.market.adapter.userside.controller.dialog;

import onl.tesseract.srp.market.adapter.serverside.bukkit.MaterialMapper;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.adapter.userside.controller.display.SignWood;
import onl.tesseract.srp.market.domain.model.shop.ShopMode;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.function.Consumer;

/**
 * Création d'un shop : l'item, son prix et le bois de la pancarte, puis un bouton par rôle. Le propriétaire choisit en
 * un clic si son shop vend l'item ou le rachète : un shop ne fait qu'une des deux.
 */
public final class ShopCreationDialog {
    private static final String PRICE_KEY = "unit_price";
    private static final int BUTTON_WIDTH = 148;

    private ShopCreationDialog() {
    }

    /**
     * @param onValidate      reçoit le rôle choisi, le prix saisi et le bois de la pancarte
     * @param onInvalidNumber appelé si le prix n'est pas un nombre entier positif ou nul
     */
    public static Dialog build(MaterialName material, MarketMessageFormatter formatter, Consumer<ShopCreationInput> onValidate,
                               Runnable onInvalidNumber) {
        Component itemName = formatter.formatItemName(material);
        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(DialogLayout.title("Nouveau shop", NamedTextColor.GOLD))
                        .body(List.of(DialogLayout.header(new ItemStack(MaterialMapper.toMaterial(material)), itemName.color(NamedTextColor.GOLD))))
                        .inputs(List.of(
                                DialogLayout.field(PRICE_KEY, "Prix d'un item (lys, 0 = gratuit)").maxLength(9).build(),
                                ShopSignWoodInput.create(SignWood.OAK)))
                        .build())
                .type(DialogType.multiAction(List.of(
                                modeButton(Component.text("Vendre aux joueurs", NamedTextColor.GREEN),
                                        Component.text("Les joueurs achètent ").append(itemName).append(Component.text(" rangé dans ton coffre.")),
                                        ShopMode.SELLING, onValidate, onInvalidNumber),
                                modeButton(Component.text("Racheter aux joueurs", NamedTextColor.AQUA),
                                        Component.text("Les joueurs te vendent leur ").append(itemName)
                                                .append(Component.text(" : ton coffre le stocke, et tu paies.")),
                                        ShopMode.BUYING, onValidate, onInvalidNumber)))
                        .exitAction(ActionButton.builder(Component.text("Annuler")).width(BUTTON_WIDTH).build())
                        .build()));
    }

    private static ActionButton modeButton(Component label, Component tooltip, ShopMode mode, Consumer<ShopCreationInput> onValidate,
                                           Runnable onInvalidNumber) {
        return ActionButton.builder(label)
                .tooltip(tooltip)
                .width(BUTTON_WIDTH)
                .action(DialogAction.customClick((response, audience) -> DialogNumberReader.findNonNegative(response, PRICE_KEY)
                        .ifPresentOrElse(price -> onValidate.accept(new ShopCreationInput(mode, price,
                                ShopSignWoodInput.find(response).orElse(SignWood.OAK))), onInvalidNumber), DialogLayout.ONE_USE))
                .build();
    }
}
