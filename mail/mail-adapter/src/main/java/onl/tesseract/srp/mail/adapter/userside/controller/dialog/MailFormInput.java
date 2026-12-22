package onl.tesseract.srp.mail.adapter.userside.controller.dialog;

import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.TextDialogInput;
import lombok.NonNull;
import onl.tesseract.srp.common.adapter.userside.dialog.DialogLayout;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;

import java.util.Optional;

/**
 * Lettre telle que le joueur l'a saisie, pas encore validée. Elle remplit de nouveau le formulaire après un refus, pour
 * que le joueur ne perde pas son texte.
 */
public record MailFormInput(@NonNull String subject, @NonNull String body) {
    /** Lettre pas encore commencée. */
    public static final MailFormInput EMPTY = new MailFormInput("", "");

    private static final String SUBJECT_KEY = "subject";
    private static final String BODY_KEY = "body";
    private static final int BODY_MAX_LINES = 12;
    private static final int BODY_HEIGHT = 120;

    /** Lit la saisie du joueur. Un champ absent est vide. */
    static MailFormInput read(DialogResponseView response) {
        return new MailFormInput(readText(response, SUBJECT_KEY, MailSubject.MAX_LENGTH),
                readText(response, BODY_KEY, MailBody.MAX_LENGTH));
    }

    DialogInput subjectField() {
        return DialogLayout.field(SUBJECT_KEY, "Sujet").maxLength(MailSubject.MAX_LENGTH).initial(subject).build();
    }

    DialogInput bodyField() {
        return DialogLayout.field(BODY_KEY, "Texte (" + MailBody.MAX_LENGTH + " caractères au plus)")
                .maxLength(MailBody.MAX_LENGTH)
                .multiline(TextDialogInput.MultilineOptions.create(BODY_MAX_LINES, BODY_HEIGHT))
                .initial(body)
                .build();
    }

    /** Le client limite déjà la saisie : seul un client modifié envoie un texte plus long, qui ne rentrerait plus dans le champ. */
    private static String readText(DialogResponseView response, String key, int maxLength) {
        String text = Optional.ofNullable(response.getText(key)).orElse("");
        return text.substring(0, Math.min(text.length(), maxLength));
    }
}
