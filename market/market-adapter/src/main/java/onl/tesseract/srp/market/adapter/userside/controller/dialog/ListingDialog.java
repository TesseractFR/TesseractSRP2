package onl.tesseract.srp.market.adapter.userside.controller.dialog;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Formulaires de mise en vente à l'hôtel des ventes : quantité et prix d'un lot d'items custom, ou prix d'un parchemin. */
public final class ListingDialog {
    private static final String QUANTITY_KEY = "quantity";
    private static final String PRICE_KEY = "price";

    private ListingDialog() {
    }

    /**
     * @param icon            icône de l'item mis en vente
     * @param itemName        nom de l'item mis en vente, avec sa qualité
     * @param ownedQuantity   quantité que le joueur possède, proposée par défaut
     * @param onValidate      reçoit les valeurs saisies, toutes des nombres entiers
     * @param onInvalidNumber appelé si une valeur n'est pas un nombre entier
     */
    public static Dialog build(ItemStack icon, Component itemName, int ownedQuantity, Consumer<ListingInput> onValidate,
                               Runnable onInvalidNumber) {
        ActionButton validate = ActionButton.builder(Component.text("Continuer", NamedTextColor.GREEN))
                .tooltip(Component.text("La taxe et ton gain s'affichent avant de confirmer."))
                .action(DialogAction.customClick((response, audience) -> findInput(response).ifPresentOrElse(onValidate, onInvalidNumber), DialogLayout.ONE_USE))
                .build();
        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(DialogLayout.title("Mettre en vente", NamedTextColor.GOLD))
                        .body(List.of(DialogLayout.header(icon, itemName, DialogLayout.labeled("Tu en as", DialogLayout.value(ownedQuantity)))))
                        .inputs(List.of(
                                DialogLayout.field(QUANTITY_KEY, "Quantité").initial(String.valueOf(ownedQuantity)).maxLength(5).build(),
                                DialogLayout.field(PRICE_KEY, "Prix du lot (lys)").maxLength(9).build()))
                        .build())
                .type(DialogType.confirmation(validate, ActionButton.builder(Component.text("Annuler")).build())));
    }

    /**
     * Un parchemin se vend seul : le formulaire ne demande que son prix, sous le plafond fixé par son contrat.
     *
     * @param icon            icône du parchemin mis en vente
     * @param scrollName      nom du parchemin
     * @param maxPrice        plafond du prix, une part de la récompense du contrat
     * @param onValidate      reçoit le prix saisi
     * @param onInvalidNumber appelé si le prix n'est pas un nombre entier
     */
    public static Dialog buildForScroll(ItemStack icon, Component scrollName, Component maxPrice, IntConsumer onValidate,
                                        Runnable onInvalidNumber) {
        ActionButton validate = ActionButton.builder(Component.text("Continuer", NamedTextColor.GREEN))
                .tooltip(Component.text("La taxe et ton gain s'affichent avant de confirmer."))
                .action(DialogAction.customClick((response, audience) -> DialogNumberReader.findNonNegative(response, PRICE_KEY)
                        .ifPresentOrElse(onValidate::accept, onInvalidNumber), DialogLayout.ONE_USE))
                .build();
        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(DialogLayout.title("Mettre en vente", NamedTextColor.GOLD))
                        .body(List.of(DialogLayout.header(icon, scrollName, DialogLayout.labeled("Prix maximal", maxPrice))))
                        .inputs(List.of(DialogLayout.field(PRICE_KEY, "Prix du parchemin (lys)").maxLength(9).build()))
                        .build())
                .type(DialogType.confirmation(validate, ActionButton.builder(Component.text("Annuler")).build())));
    }

    private static Optional<ListingInput> findInput(DialogResponseView response) {
        return DialogNumberReader.findNonNegative(response, QUANTITY_KEY)
                .flatMap(quantity -> DialogNumberReader.findNonNegative(response, PRICE_KEY)
                        .map(price -> new ListingInput(quantity, price)));
    }
}
