package onl.tesseract.srp.mail.adapter.userside.controller.dialog;

import net.kyori.adventure.text.Component;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.userside.controller.message.MailMessageFormatter;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.exception.MailException;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSource;
import onl.tesseract.srp.mail.domain.port.userside.MailSendingService;
import onl.tesseract.srp.mail.domain.port.userside.SystemMailService;
import org.bukkit.entity.Player;

import java.util.function.BiConsumer;

/** Fait écrire une lettre à un joueur, puis l'envoie. Après un refus, le formulaire revient avec la saisie et la raison du refus. */
@org.springframework.stereotype.Component
public class MailWriter {
    private final MailSendingService mailSendingService;
    private final SystemMailService systemMailService;
    private final MailMessageFormatter mailMessageFormatter;

    public MailWriter(MailSendingService mailSendingService, SystemMailService systemMailService, MailMessageFormatter mailMessageFormatter) {
        this.mailSendingService = mailSendingService;
        this.systemMailService = systemMailService;
        this.mailMessageFormatter = mailMessageFormatter;
    }

    /** Ouvre le formulaire d'une lettre adressée à ce joueur. */
    public void writeTo(Player writer, PlayerId recipient) {
        PlayerId sender = new PlayerId(writer.getUniqueId());
        openForm(writer, recipient, (subject, body) -> mailSendingService.send(sender, recipient, subject, body));
    }

    /** Ouvre le formulaire d'une lettre du staff à ce joueur. Elle part au nom du serveur, pas du membre du staff. */
    public void writeAsStaff(Player writer, PlayerId recipient) {
        openForm(writer, recipient, (subject, body) -> systemMailService.send(recipient, SystemMailSource.STAFF, subject, body));
    }

    private void openForm(Player writer, PlayerId recipient, BiConsumer<MailSubject, MailBody> sending) {
        showForm(writer, recipient, sending, MailFormInput.EMPTY, mailMessageFormatter.formatWritingInstruction());
    }

    private void showForm(Player writer, PlayerId recipient, BiConsumer<MailSubject, MailBody> sending, MailFormInput form,
                          Component notice) {
        writer.showDialog(MailWritingDialog.build(mailMessageFormatter.formatPlayerName(recipient), form, notice,
                input -> send(writer, recipient, sending, input)));
    }

    /** Un refus s'affiche dans le formulaire : le tchat est caché derrière lui. */
    private void send(Player writer, PlayerId recipient, BiConsumer<MailSubject, MailBody> sending, MailFormInput input) {
        try {
            sending.accept(new MailSubject(input.subject()), new MailBody(input.body()));
            writer.sendMessage(mailMessageFormatter.formatMailSent(recipient));
        } catch (MailException refusal) {
            showForm(writer, recipient, sending, input, mailMessageFormatter.formatRefusalReason(refusal));
        }
    }
}
