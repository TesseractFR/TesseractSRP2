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
import onl.tesseract.srp.market.adapter.userside.controller.display.SignWood;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopTerms;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.function.Consumer;

/**
 * Gestion d'un shop par son propriétaire : changer le prix et le bois de la pancarte, basculer entre vente et rachat,
 * ou supprimer le shop. Le stock se gère en ouvrant le conteneur.
 */
public final class ShopManagementDialog {
    private static final String PRICE_KEY = "unit_price";
    private static final int SINGLE_COLUMN = 1;

    private ShopManagementDialog() {
    }

    /**
     * @param currentWood     bois actuel de la pancarte, sélectionné
     * @param onSave          reçoit le prix et le bois choisis, pour garder le même rôle
     * @param onSwitchMode    reçoit le prix et le bois choisis, pour basculer le rôle
     * @param onDelete        supprime le shop
     * @param onInvalidNumber appelé si le prix n'est pas un nombre entier positif ou nul
     */
    public static Dialog build(Shop shop, MarketMessageFormatter formatter, SignWood currentWood, Consumer<ShopManagementInput> onSave,
                               Consumer<ShopManagementInput> onSwitchMode, Runnable onDelete, Runnable onInvalidNumber) {
        ShopTerms terms = shop.getTerms();
        Component role = DialogLayout.labeled(terms.isSelling() ? "Vend à" : "Rachète à",
                formatter.formatPrice(terms.unitPrice()).append(Component.text(" l'unité", NamedTextColor.WHITE)));
        ActionButton switchMode = inputButton(
                terms.isSelling() ? Component.text("Passer en rachat", NamedTextColor.AQUA) : Component.text("Passer en vente", NamedTextColor.GREEN),
                Component.text(terms.isSelling() ? "Ton shop rachètera l'item au lieu de le vendre." : "Ton shop vendra l'item au lieu de le racheter."),
                onSwitchMode, onInvalidNumber);
        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(DialogLayout.title("Ton shop", NamedTextColor.GOLD))
                        .body(List.of(DialogLayout.header(new ItemStack(MaterialMapper.toMaterial(shop.getMaterial())),
                                formatter.formatItemName(shop.getMaterial()).color(NamedTextColor.GOLD), role)))
                        .inputs(List.of(
                                DialogLayout.field(PRICE_KEY, "Prix d'un item (lys, 0 = gratuit)")
                                        .initial(String.valueOf(terms.unitPrice().value().intValueExact())).maxLength(9).build(),
                                ShopSignWoodInput.create(currentWood)))
                        .build())
                .type(DialogType.multiAction(List.of(
                                inputButton(Component.text("Enregistrer", NamedTextColor.GREEN),
                                        Component.text("Garde le même rôle, avec ce prix et cette pancarte."), onSave, onInvalidNumber),
                                switchMode,
                                ActionButton.builder(Component.text("Supprimer le shop", NamedTextColor.RED))
                                        .tooltip(Component.text("Le conteneur et son contenu restent en place."))
                                        .width(DialogLayout.WIDTH)
                                        .action(DialogAction.customClick((response, audience) -> onDelete.run(), DialogLayout.ONE_USE))
                                        .build()))
                        .columns(SINGLE_COLUMN)
                        .exitAction(ActionButton.builder(Component.text("Fermer")).width(DialogLayout.WIDTH).build())
                        .build()));
    }

    private static ActionButton inputButton(Component label, Component tooltip, Consumer<ShopManagementInput> onInput,
                                            Runnable onInvalidNumber) {
        return ActionButton.builder(label)
                .tooltip(tooltip)
                .width(DialogLayout.WIDTH)
                .action(DialogAction.customClick((response, audience) -> DialogNumberReader.findNonNegative(response, PRICE_KEY)
                        .ifPresentOrElse(price -> onInput.accept(new ShopManagementInput(price,
                                ShopSignWoodInput.find(response).orElse(SignWood.OAK))), onInvalidNumber), DialogLayout.ONE_USE))
                .build();
    }
}
