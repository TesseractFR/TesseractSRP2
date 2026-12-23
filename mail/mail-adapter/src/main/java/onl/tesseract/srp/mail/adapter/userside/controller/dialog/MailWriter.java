package onl.tesseract.srp.mail.adapter.userside.controller.dialog;

import net.kyori.adventure.text.Component;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.userside.controller.menu.MailAttachmentMenu;
import onl.tesseract.srp.mail.adapter.userside.controller.menu.MailAttachmentSelection;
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

    /** Ouvre le formulaire d'une lettre adressée à ce joueur, qui peut porter des objets. */
    public void writeTo(Player writer, PlayerId recipient) {
        PlayerId sender = new PlayerId(writer.getUniqueId());
        MailAttachmentSelection selection = new MailAttachmentSelection();
        Writing writing = new Writing(writer, recipient, true, selection,
                (subject, body) -> mailSendingService.send(sender, recipient, subject, body, selection.toSnapshots()));
        showForm(writing, MailFormInput.EMPTY, mailMessageFormatter.formatWritingInstruction());
    }

    /** Ouvre le formulaire d'une lettre du staff à ce joueur. Elle part au nom du serveur, pas du membre du staff. */
    public void writeAsStaff(Player writer, PlayerId recipient) {
        Writing writing = new Writing(writer, recipient, false, new MailAttachmentSelection(),
                (subject, body) -> systemMailService.send(recipient, SystemMailSource.STAFF, subject, body));
        showForm(writing, MailFormInput.EMPTY, mailMessageFormatter.formatWritingInstruction());
    }

    private void showForm(Writing writing, MailFormInput form, Component notice) {
        String recipientName = mailMessageFormatter.formatPlayerName(writing.recipient());
        writing.writer().showDialog(writing.canAttachItems()
                ? MailWritingDialog.buildWithAttachments(recipientName, form, notice, writing.selection().size(),
                        input -> send(writing, input), input -> chooseAttachments(writing, input))
                : MailWritingDialog.build(recipientName, form, notice, input -> send(writing, input)));
    }

    private void chooseAttachments(Writing writing, MailFormInput input) {
        writing.selection().removeChangedItems(writing.writer().getInventory());
        new MailAttachmentMenu(writing.selection(), mailSendingService, mailMessageFormatter,
                () -> showForm(writing, input, mailMessageFormatter.formatWritingInstruction())).open(writing.writer());
    }

    /** Un refus s'affiche dans le formulaire : le tchat est caché derrière lui. */
    private void send(Writing writing, MailFormInput input) {
        try {
            writing.sending().accept(new MailSubject(input.subject()), new MailBody(input.body()));
            writing.writer().sendMessage(mailMessageFormatter.formatMailSent(writing.recipient()));
        } catch (MailException refusal) {
            showForm(writing, input, mailMessageFormatter.formatRefusalReason(refusal));
        }
    }

    /** Lettre en cours d'écriture, avec ce qui ne change pas d'un affichage du formulaire à l'autre. */
    private record Writing(Player writer, PlayerId recipient, boolean canAttachItems, MailAttachmentSelection selection,
                           BiConsumer<MailSubject, MailBody> sending) {
    }
}
