package onl.tesseract.srp.market.adapter.userside.controller.dialog;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.srp.common.adapter.userside.dialog.DialogLayout;

import java.util.List;

/** Confirmation d'une action qui coûte ou rapporte des lys : l'objet en en-tête, puis le détail en lignes courtes. */
public final class ConfirmationDialog {

    private ConfirmationDialog() {
    }

    /**
     * @param body         l'objet concerné et le détail, une ligne « libellé : valeur » chacune ({@link DialogLayout#body})
     * @param confirmLabel libellé du bouton de confirmation, par exemple « Acheter »
     * @param onConfirm    appelé par le bouton de confirmation
     * @param onCancel     appelé par le bouton d'annulation, par exemple pour rouvrir le menu précédent
     */
    public static Dialog build(Component title, List<DialogBody> body, String confirmLabel, Runnable onConfirm, Runnable onCancel) {
        ActionButton confirm = ActionButton.builder(Component.text(confirmLabel, NamedTextColor.GREEN))
                .action(DialogAction.customClick((response, audience) -> onConfirm.run(), DialogLayout.ONE_USE))
                .build();
        ActionButton cancel = ActionButton.builder(Component.text("Annuler"))
                .action(DialogAction.customClick((response, audience) -> onCancel.run(), DialogLayout.ONE_USE))
                .build();
        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(title).body(body).build())
                .type(DialogType.confirmation(confirm, cancel)));
    }
}
