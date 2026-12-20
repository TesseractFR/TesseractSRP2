package onl.tesseract.srp.market.adapter.userside.controller.dialog;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Formulaire de recherche de l'hôtel des ventes : un texte à chercher dans le nom des items et des vendeurs. */
public final class AuctionSearchDialog {
    private static final String TEXT_KEY = "text";
    private static final int MAX_TEXT_LENGTH = 50;

    private AuctionSearchDialog() {
    }

    /**
     * @param currentText recherche en cours, proposée par défaut
     * @param onSearch    reçoit le texte saisi, vide pour tout afficher
     * @param onCancel    appelé par le bouton d'annulation, par exemple pour rouvrir le menu précédent
     */
    public static Dialog build(String currentText, Consumer<String> onSearch, Runnable onCancel) {
        ActionButton search = ActionButton.builder(Component.text("Rechercher", NamedTextColor.GREEN))
                .action(DialogAction.customClick((response, audience) ->
                        onSearch.accept(Optional.ofNullable(response.getText(TEXT_KEY)).orElse("")), DialogLayout.ONE_USE))
                .build();
        ActionButton cancel = ActionButton.builder(Component.text("Annuler"))
                .action(DialogAction.customClick((response, audience) -> onCancel.run(), DialogLayout.ONE_USE))
                .build();
        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(DialogLayout.title("Rechercher une annonce", NamedTextColor.GOLD))
                        .inputs(List.of(DialogLayout.field(TEXT_KEY, "Nom d'un item ou d'un vendeur")
                                .initial(currentText).maxLength(MAX_TEXT_LENGTH).build()))
                        .build())
                .type(DialogType.confirmation(search, cancel)));
    }
}
