package onl.tesseract.srp.mail.adapter.userside.controller.message;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.sender.MailSender;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import org.bukkit.Bukkit;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/** Formate les textes du courrier affichés aux joueurs. */
@org.springframework.stereotype.Component
public class MailMessageFormatter {
    private static final DateTimeFormatter SENT_AT_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());

    /** @return le nom de l'expéditeur, ou « Joueur inconnu » si le serveur ne connaît pas son nom */
    public String formatSender(MailSender sender) {
        return switch (sender) {
            case PlayerMailSender(PlayerId player) ->
                    Optional.ofNullable(Bukkit.getOfflinePlayer(player.value()).getName()).orElse("Joueur inconnu");
        };
    }

    public String formatSentAt(Instant sentAt) {
        return SENT_AT_FORMAT.format(sentAt);
    }
}
