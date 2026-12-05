package onl.tesseract.srp.market.adapter.userside.controller.dialog;

import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.srp.market.adapter.userside.controller.display.SignWood;

import java.util.Arrays;
import java.util.Optional;

/** Liste du bois de la pancarte, dans les formulaires de création et de gestion d'un shop. */
final class ShopSignWoodInput {
    static final String KEY = "sign_wood";

    private ShopSignWoodInput() {
    }

    /** @return la liste des bois, {@code current} sélectionné */
    static DialogInput create(SignWood current) {
        return DialogInput.singleOption(KEY, Component.text("Pancarte", NamedTextColor.WHITE), Arrays.stream(SignWood.values())
                        .map(wood -> SingleOptionDialogInput.OptionEntry.create(wood.name(), Component.text(wood.getLabel()), wood == current))
                        .toList())
                .width(DialogLayout.WIDTH)
                .build();
    }

    /** @return le bois choisi, ou {@link Optional#empty()} si la réponse ne correspond à aucun bois */
    static Optional<SignWood> find(DialogResponseView response) {
        return Optional.ofNullable(response.getText(KEY))
                .flatMap(id -> Arrays.stream(SignWood.values()).filter(wood -> wood.name().equals(id)).findFirst());
    }
}
