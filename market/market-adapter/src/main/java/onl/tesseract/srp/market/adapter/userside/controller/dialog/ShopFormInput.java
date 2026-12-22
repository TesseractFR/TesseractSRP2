package onl.tesseract.srp.market.adapter.userside.controller.dialog;

import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import lombok.NonNull;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.srp.common.adapter.userside.dialog.DialogLayout;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.market.adapter.userside.controller.display.SignWood;
import onl.tesseract.srp.market.domain.model.shop.ShopMode;
import onl.tesseract.srp.market.domain.model.shop.ShopTerms;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Prix d'un item et bois de la pancarte, saisis dans les formulaires de création et de gestion d'un shop. Les deux
 * formulaires affichent et lisent ces champs ici, pour rester alignés.
 */
public record ShopFormInput(@NonNull MoneyValue unitPrice, @NonNull SignWood signWood) {
    private static final String PRICE_KEY = "unit_price";
    private static final String SIGN_WOOD_KEY = "sign_wood";
    private static final String PRICE_LABEL = "Prix d'un item (lys, 0 = gratuit)";
    private static final int PRICE_MAX_LENGTH = 9;

    /** @return les termes du shop dans ce rôle, au prix saisi */
    public ShopTerms toTerms(ShopMode mode) {
        return new ShopTerms(mode, unitPrice);
    }

    /** @return les champs vides d'un nouveau shop, le bois {@code wood} sélectionné */
    static List<DialogInput> create(SignWood wood) {
        return List.of(priceField().build(), signWoodField(wood));
    }

    /** @return les champs d'un shop existant, remplis avec son prix et son bois */
    static List<DialogInput> create(MoneyValue currentPrice, SignWood currentWood) {
        return List.of(priceField().initial(String.valueOf(currentPrice.value().intValueExact())).build(), signWoodField(currentWood));
    }

    /**
     * @return le prix et le bois saisis, ou {@link Optional#empty()} si le prix n'est pas un nombre entier positif ou nul.
     * Un bois inconnu redevient du chêne.
     */
    static Optional<ShopFormInput> find(DialogResponseView response) {
        return DialogNumberReader.findNonNegative(response, PRICE_KEY)
                .map(price -> new ShopFormInput(MoneyValue.of(price), findSignWood(response).orElse(SignWood.OAK)));
    }

    private static TextDialogInput.Builder priceField() {
        return DialogLayout.field(PRICE_KEY, PRICE_LABEL).maxLength(PRICE_MAX_LENGTH);
    }

    private static DialogInput signWoodField(SignWood current) {
        return DialogInput.singleOption(SIGN_WOOD_KEY, Component.text("Pancarte", NamedTextColor.WHITE), Arrays.stream(SignWood.values())
                        .map(wood -> SingleOptionDialogInput.OptionEntry.create(wood.name(), Component.text(wood.getLabel()), wood == current))
                        .toList())
                .width(DialogLayout.WIDTH)
                .build();
    }

    private static Optional<SignWood> findSignWood(DialogResponseView response) {
        return Optional.ofNullable(response.getText(SIGN_WOOD_KEY))
                .flatMap(id -> Arrays.stream(SignWood.values()).filter(wood -> wood.name().equals(id)).findFirst());
    }
}
