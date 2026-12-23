package onl.tesseract.srp.mail.adapter.userside.controller.dialog;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.srp.common.adapter.userside.dialog.DialogLayout;
import onl.tesseract.srp.mail.domain.model.Mail;

import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;

/** Formulaire d'écriture d'une lettre. Le destinataire est le propriétaire de la boîte cliquée. */
public final class MailWritingDialog {
    /** Un bouton ne sert qu'une fois, et reste valable longtemps : écrire une lettre peut prendre du temps. */
    private static final ClickCallback.Options BUTTON_OPTIONS =
            ClickCallback.Options.builder().uses(1).lifetime(Duration.ofHours(2)).build();

    private static final int BUTTON_COLUMNS = 2;

    private MailWritingDialog() {
    }

    /**
     * Formulaire d'une lettre sans objet.
     *
     * @param recipientName nom affiché du destinataire, qui ne peut pas être changé
     * @param input         valeurs déjà remplies
     * @param notice        ligne au-dessus des champs : une consigne, ou la raison du dernier refus
     * @param onSend        reçoit la lettre saisie
     */
    public static Dialog build(String recipientName, MailFormInput input, Component notice, Consumer<MailFormInput> onSend) {
        return create(recipientName, input, notice, DialogType.confirmation(createSendButton(onSend), createCancelButton()));
    }

    /**
     * Formulaire d'une lettre qui peut porter des objets.
     *
     * @param attachmentCount nombre d'objets déjà joints
     * @param onAttach        reçoit la lettre saisie quand le joueur veut choisir les objets à joindre
     */
    public static Dialog buildWithAttachments(String recipientName, MailFormInput input, Component notice, int attachmentCount,
                                              Consumer<MailFormInput> onSend, Consumer<MailFormInput> onAttach) {
        Component attachLabel = Component.text("Objets joints : " + attachmentCount + " / " + Mail.MAX_ATTACHMENTS, NamedTextColor.AQUA);
        return create(recipientName, input, notice,
                DialogType.multiAction(List.of(createSendButton(onSend), createInputButton(attachLabel, onAttach)))
                        .columns(BUTTON_COLUMNS)
                        .exitAction(createCancelButton())
                        .build());
    }

    private static Dialog create(String recipientName, MailFormInput input, Component notice, DialogType type) {
        Component header = DialogLayout.labeled("Destinataire", Component.text(recipientName, NamedTextColor.WHITE))
                .appendNewline().appendNewline().append(notice);
        return Dialog.create(factory -> factory.empty()
                .base(DialogBase.builder(DialogLayout.title("Écrire une lettre", NamedTextColor.GOLD))
                        .body(List.of(DialogBody.plainMessage(header, DialogLayout.WIDTH)))
                        .inputs(List.of(input.subjectField(), input.bodyField()))
                        .build())
                .type(type));
    }

    private static ActionButton createSendButton(Consumer<MailFormInput> onSend) {
        return createInputButton(Component.text("Envoyer", NamedTextColor.GREEN), onSend);
    }

    private static ActionButton createInputButton(Component label, Consumer<MailFormInput> onClick) {
        return ActionButton.builder(label)
                .action(DialogAction.customClick((response, audience) -> onClick.accept(MailFormInput.read(response)), BUTTON_OPTIONS))
                .build();
    }

    private static ActionButton createCancelButton() {
        return ActionButton.builder(Component.text("Annuler")).build();
    }
}
