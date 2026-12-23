package onl.tesseract.srp.mail.adapter.userside.controller.dialog;

import net.kyori.adventure.text.Component;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.userside.controller.menu.MailAttachmentMenu;
import onl.tesseract.srp.mail.adapter.userside.controller.menu.MailAttachmentSelection;
import onl.tesseract.srp.mail.adapter.userside.controller.message.MailMessageFormatter;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.exception.MailException;
import onl.tesseract.srp.mail.domain.port.userside.MailPostageService;
import onl.tesseract.srp.mail.domain.port.userside.MailSendingService;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntFunction;

/** Fait écrire une lettre à un joueur, puis l'envoie. Après un refus, le formulaire revient avec la saisie et la raison du refus. */
@org.springframework.stereotype.Component
public class MailWriter {
    private final MailSendingService mailSendingService;
    private final MailPostageService mailPostageService;
    private final MailMessageFormatter mailMessageFormatter;

    public MailWriter(MailSendingService mailSendingService, MailPostageService mailPostageService, MailMessageFormatter mailMessageFormatter) {
        this.mailSendingService = mailSendingService;
        this.mailPostageService = mailPostageService;
        this.mailMessageFormatter = mailMessageFormatter;
    }

    /** Ouvre le formulaire d'une lettre adressée à ce joueur, qui peut porter des objets. */
    public void writeTo(Player writer, PlayerId recipient) {
        PlayerId sender = new PlayerId(writer.getUniqueId());
        MailAttachmentSelection selection = new MailAttachmentSelection();
        Writing writing = new Writing(writer, recipient, selection, this::createPostageLines,
                (subject, body) -> mailSendingService.send(sender, recipient, subject, body, selection.toSnapshots()));
        showForm(writing, MailFormInput.EMPTY, mailMessageFormatter.formatWritingInstruction());
    }

    /**
     * Ouvre le formulaire d'une lettre du staff à ce joueur. Elle part au nom du serveur, pas du membre du staff, mais ses
     * objets viennent de l'inventaire de celui qui écrit. Elle est gratuite.
     */
    public void writeAsStaff(Player writer, PlayerId recipient) {
        PlayerId staffMember = new PlayerId(writer.getUniqueId());
        MailAttachmentSelection selection = new MailAttachmentSelection();
        Writing writing = new Writing(writer, recipient, selection, attachmentCount -> List.of(),
                (subject, body) -> mailSendingService.sendAsStaff(staffMember, recipient, subject, body, selection.toSnapshots()));
        showForm(writing, MailFormInput.EMPTY, mailMessageFormatter.formatWritingInstruction());
    }

    private List<Component> createPostageLines(int attachmentCount) {
        return mailMessageFormatter.formatPostageLines(mailPostageService.getPostage(attachmentCount), mailPostageService.getPostage(1));
    }

    private void showForm(Writing writing, MailFormInput form, Component notice) {
        String recipientName = mailMessageFormatter.formatPlayerName(writing.recipient());
        int attachmentCount = writing.selection().size();
        Component noticeWithPostage = notice;
        for (Component postageLine : writing.postageLines().apply(attachmentCount)) {
            noticeWithPostage = noticeWithPostage.appendNewline().append(postageLine);
        }
        writing.writer().showDialog(MailWritingDialog.build(recipientName, form, noticeWithPostage, attachmentCount,
                input -> send(writing, input), input -> chooseAttachments(writing, input)));
    }

    private void chooseAttachments(Writing writing, MailFormInput input) {
        writing.selection().removeChangedItems(writing.writer().getInventory());
        new MailAttachmentMenu(writing.selection(), mailSendingService, mailMessageFormatter, writing.postageLines(),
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

    /**
     * Lettre en cours d'écriture, avec ce qui ne change pas d'un affichage du formulaire à l'autre.
     *
     * @param postageLines donne les lignes de frais de port à afficher pour un nombre d'objets joints, aucune si c'est gratuit
     */
    private record Writing(Player writer, PlayerId recipient, MailAttachmentSelection selection,
                           IntFunction<List<Component>> postageLines, BiConsumer<MailSubject, MailBody> sending) {
    }
}
