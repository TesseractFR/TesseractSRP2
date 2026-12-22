package onl.tesseract.srp.mail.adapter.userside.controller.event;

import onl.tesseract.srp.mail.adapter.userside.controller.message.MailMessageFormatter;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.event.MailReceivedEvent;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Prévient le destinataire d'une lettre s'il est connecté. Sinon, il l'apprend à sa prochaine connexion. */
@Component
public class MailReceivedListener {
    private final MailMessageFormatter mailMessageFormatter;

    public MailReceivedListener(MailMessageFormatter mailMessageFormatter) {
        this.mailMessageFormatter = mailMessageFormatter;
    }

    @EventListener
    public void onMailReceived(MailReceivedEvent event) {
        Mail mail = event.mail();
        Optional.ofNullable(Bukkit.getPlayer(mail.getRecipient().value()))
                .ifPresent(recipient -> {
                    recipient.sendMessage(mailMessageFormatter.formatMailReceived(mail.getSender()));
                    recipient.playSound(recipient.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 1f, 1f);
                });
    }
}
