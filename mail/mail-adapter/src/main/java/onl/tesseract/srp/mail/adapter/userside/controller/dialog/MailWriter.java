package onl.tesseract.srp.mail.adapter.userside.controller.dialog;

import net.kyori.adventure.text.Component;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.userside.controller.message.MailMessageFormatter;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.exception.MailException;
import onl.tesseract.srp.mail.domain.port.userside.MailSendingService;
import org.bukkit.entity.Player;

/** Fait écrire une lettre à un joueur, puis l'envoie. Après un refus, le formulaire revient avec la saisie et la raison du refus. */
@org.springframework.stereotype.Component
public class MailWriter {
    private final MailSendingService mailSendingService;
    private final MailMessageFormatter mailMessageFormatter;

    public MailWriter(MailSendingService mailSendingService, MailMessageFormatter mailMessageFormatter) {
        this.mailSendingService = mailSendingService;
        this.mailMessageFormatter = mailMessageFormatter;
    }

    /** Ouvre le formulaire d'une lettre adressée à ce joueur. */
    public void writeTo(Player writer, PlayerId recipient) {
        showForm(writer, recipient, MailFormInput.EMPTY, mailMessageFormatter.formatWritingInstruction());
    }

    private void showForm(Player writer, PlayerId recipient, MailFormInput form, Component notice) {
        writer.showDialog(MailWritingDialog.build(mailMessageFormatter.formatPlayerName(recipient), form, notice,
                input -> send(writer, recipient, input)));
    }

    /** Un refus s'affiche dans le formulaire : le tchat est caché derrière lui. */
    private void send(Player writer, PlayerId recipient, MailFormInput input) {
        try {
            mailSendingService.send(new PlayerId(writer.getUniqueId()), recipient,
                    new MailSubject(input.subject()), new MailBody(input.body()));
            writer.sendMessage(mailMessageFormatter.formatMailSent(recipient));
        } catch (MailException refusal) {
            showForm(writer, recipient, input, mailMessageFormatter.formatRefusalReason(refusal));
        }
    }
}
