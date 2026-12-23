package onl.tesseract.srp.mail.adapter.userside.controller.message;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.exception.AttachedItemsMissingException;
import onl.tesseract.srp.mail.domain.model.exception.InvalidMailBodyException;
import onl.tesseract.srp.mail.domain.model.exception.InvalidMailSubjectException;
import onl.tesseract.srp.mail.domain.model.exception.ItemNotSendableException;
import onl.tesseract.srp.mail.domain.model.exception.MailAttachmentNotFoundException;
import onl.tesseract.srp.mail.domain.model.exception.MailException;
import onl.tesseract.srp.mail.domain.model.exception.MailHasUnclaimedAttachmentsException;
import onl.tesseract.srp.mail.domain.model.exception.MailNotFoundException;
import onl.tesseract.srp.mail.domain.model.exception.MailNotOwnedException;
import onl.tesseract.srp.mail.domain.model.exception.MailboxAlreadyPlacedException;
import onl.tesseract.srp.mail.domain.model.exception.MailboxNotFoundException;
import onl.tesseract.srp.mail.domain.model.exception.MailboxNotOwnedException;
import onl.tesseract.srp.mail.domain.model.exception.MailboxOutsideCampementException;
import onl.tesseract.srp.mail.domain.model.exception.NotEnoughInventorySpaceException;
import onl.tesseract.srp.mail.domain.model.exception.NotEnoughMoneyForPostageException;
import onl.tesseract.srp.mail.domain.model.exception.SelfMailException;
import onl.tesseract.srp.mail.domain.model.exception.TooManyAttachmentsException;
import onl.tesseract.srp.mail.domain.model.sender.MailSender;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSource;
import org.bukkit.Bukkit;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import static net.kyori.adventure.text.Component.text;

/** Formate les textes du courrier affichés aux joueurs. */
@org.springframework.stereotype.Component
public class MailMessageFormatter {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());
    private static final Component PREFIX = Component.empty()
            .append(text("[", NamedTextColor.GOLD, TextDecoration.BOLD))
            .append(text("Courrier", NamedTextColor.YELLOW))
            .append(text("] ", NamedTextColor.GOLD, TextDecoration.BOLD));
    /** Suite de caractères sans espace qui dépasse la largeur d'une ligne de description. */
    private static final Pattern TOO_LONG_WORD = Pattern.compile("(\\S{35})(?=\\S)");

    /** @return le nom de l'expéditeur, ou « Joueur inconnu » si le serveur ne connaît pas son nom */
    public String formatSender(MailSender sender) {
        return switch (sender) {
            case PlayerMailSender(PlayerId player) -> formatPlayerName(player);
            case SystemMailSender(SystemMailSource source) -> formatSource(source);
        };
    }

    private static String formatSource(SystemMailSource source) {
        return switch (source) {
            case STAFF -> "l'équipe du serveur";
        };
    }

    /** @return le nom du joueur, ou « Joueur inconnu » si le serveur ne le connaît pas */
    public String formatPlayerName(PlayerId player) {
        return Optional.ofNullable(Bukkit.getOfflinePlayer(player.value()).getName()).orElse("Joueur inconnu");
    }

    /** Consigne du formulaire d'écriture. */
    public Component formatWritingInstruction() {
        return text("Le sujet est obligatoire, le texte peut rester vide.", NamedTextColor.GRAY);
    }

    /**
     * Frais de port de la lettre en cours d'écriture.
     *
     * @param postage              frais des objets déjà joints
     * @param postagePerAttachment frais de chaque objet
     * @return une ligne, ou une liste vide si l'envoi d'objets est gratuit
     */
    public List<Component> formatPostageLines(MoneyValue postage, MoneyValue postagePerAttachment) {
        if (postagePerAttachment.value().signum() == 0) {
            return List.of();
        }
        return List.of(text("Frais de port : ", NamedTextColor.GRAY)
                .append(text(postage.value() + " lys", NamedTextColor.GOLD))
                .append(text(" (" + postagePerAttachment.value() + " lys par objet joint)", NamedTextColor.GRAY)));
    }

    /** Message à l'expéditeur dont la lettre est partie. */
    public Component formatMailSent(PlayerId recipient) {
        return PREFIX.append(text("Ta lettre est envoyée à ", NamedTextColor.GRAY))
                .append(text(formatPlayerName(recipient), NamedTextColor.YELLOW))
                .append(text(".", NamedTextColor.GRAY));
    }

    /** Message au joueur qui clique sur une boîte restée hors du campement de son propriétaire. */
    public Component formatMailboxOutOfService() {
        return PREFIX.append(text("Cette boîte aux lettres n'est plus en service.", NamedTextColor.RED));
    }

    /** Message au destinataire connecté qui reçoit une lettre. */
    public Component formatMailReceived(MailSender sender) {
        return PREFIX.append(text("Tu as reçu une lettre de ", NamedTextColor.GRAY))
                .append(text(formatSender(sender), NamedTextColor.YELLOW))
                .append(text(". Elle t'attend dans ta boîte aux lettres.", NamedTextColor.GRAY));
    }

    /** Rappel à la connexion d'un joueur qui a du courrier à lire. */
    public Component formatUnreadCount(int unreadCount) {
        return PREFIX.append(text("Tu as ", NamedTextColor.GRAY))
                .append(text(unreadCount, NamedTextColor.YELLOW))
                .append(text(unreadCount == 1 ? " lettre non lue." : " lettres non lues.", NamedTextColor.GRAY));
    }

    /** Bilan d'une récupération groupée. Les objets qui restent n'avaient pas la place. */
    public Component formatClaimedItems(int claimedCount, int remainingCount) {
        Component claimed = PREFIX.append(text("Objets récupérés : ", NamedTextColor.GRAY))
                .append(text(claimedCount, NamedTextColor.YELLOW))
                .append(text(".", NamedTextColor.GRAY));
        return remainingCount == 0
                ? claimed
                : claimed.append(text(" Ton inventaire est plein, il en reste " + remainingCount + ".", NamedTextColor.RED));
    }

    public String formatSentAt(Instant sentAt) {
        return DATE_FORMAT.format(sentAt);
    }

    public String formatExpirationDate(Instant expirationDate) {
        return DATE_FORMAT.format(expirationDate);
    }

    /** Coupe les mots trop longs : les descriptions d'item ne passent à la ligne que sur les espaces. */
    public String formatBody(MailBody body) {
        return TOO_LONG_WORD.matcher(body.value()).replaceAll("$1 ");
    }

    /** Traduit un refus métier du courrier en message dans le tchat du joueur. */
    public Component formatRefusal(MailException refusal) {
        return PREFIX.append(formatRefusalReason(refusal));
    }

    /** @return la raison d'un refus métier du courrier, sans le préfixe du tchat, pour l'afficher dans un formulaire */
    public Component formatRefusalReason(MailException refusal) {
        String reason = switch (refusal) {
            case InvalidMailSubjectException ignored -> "Le sujet doit faire entre 1 et " + MailSubject.MAX_LENGTH + " caractères.";
            case InvalidMailBodyException ignored -> "Le texte doit faire au plus " + MailBody.MAX_LENGTH + " caractères.";
            case MailNotFoundException ignored -> "Cette lettre n'existe plus.";
            case SelfMailException ignored -> "Tu ne peux pas t'écrire à toi-même.";
            case MailNotOwnedException ignored -> "Cette lettre ne t'est pas adressée.";
            case MailboxNotFoundException ignored -> "Tu n'as pas posé de boîte aux lettres.";
            case MailboxOutsideCampementException ignored -> "Ta boîte aux lettres se pose dans ton propre campement.";
            case MailboxAlreadyPlacedException ignored -> "Tu as déjà une boîte aux lettres. Casse-la pour la déplacer.";
            case MailboxNotOwnedException ignored -> "Seul son propriétaire peut casser cette boîte aux lettres.";
            case TooManyAttachmentsException ignored -> "Une lettre porte au plus " + Mail.MAX_ATTACHMENTS + " objets.";
            case ItemNotSendableException ignored ->
                    "Cet objet ne s'envoie pas par courrier : les parchemins de contrat et les contenants remplis sont interdits.";
            case AttachedItemsMissingException ignored -> "Un des objets joints n'est plus dans ton inventaire. Choisis-les de nouveau.";
            case MailAttachmentNotFoundException ignored -> "Tu as déjà récupéré cet objet.";
            case NotEnoughInventorySpaceException ignored -> "Ton inventaire n'a pas la place pour cet objet.";
            case NotEnoughMoneyForPostageException notEnoughMoney ->
                    "Tu n'as pas assez de lys : les frais de port sont de " + notEnoughMoney.getPostage().value() + " lys.";
            case MailHasUnclaimedAttachmentsException ignored -> "Récupère d'abord les objets de cette lettre.";
        };
        return text(reason, NamedTextColor.RED);
    }
}
