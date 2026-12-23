package onl.tesseract.srp.mail.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.port.serverside.EventPublisher;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailBody;
import onl.tesseract.srp.mail.domain.model.MailSubject;
import onl.tesseract.srp.mail.domain.model.attachment.ItemSnapshot;
import onl.tesseract.srp.mail.domain.model.event.MailReceivedEvent;
import onl.tesseract.srp.mail.domain.model.exception.AttachedItemsMissingException;
import onl.tesseract.srp.mail.domain.model.exception.ItemNotSendableException;
import onl.tesseract.srp.mail.domain.model.exception.NotEnoughMoneyForPostageException;
import onl.tesseract.srp.mail.domain.model.exception.SelfMailException;
import onl.tesseract.srp.mail.domain.model.exception.TooManyAttachmentsException;
import onl.tesseract.srp.mail.domain.model.sender.PlayerMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSender;
import onl.tesseract.srp.mail.domain.model.sender.SystemMailSource;
import onl.tesseract.srp.mail.domain.port.serverside.MailInventoryPort;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;
import onl.tesseract.srp.mail.domain.port.serverside.SendableItemPort;

import java.time.Clock;
import java.util.List;

/**
 * Envoie une lettre écrite par un joueur, en son nom ou au nom du serveur s'il est du staff. Le destinataire n'a pas besoin
 * d'être connecté : la lettre l'attend.
 */
public class MailSendingService {
    private final MailRepository mailRepository;
    private final MailInventoryPort mailInventoryPort;
    private final SendableItemPort sendableItemPort;
    private final MailPostageService mailPostageService;
    private final EventPublisher eventPublisher;
    private final Clock clock;

    public MailSendingService(@NonNull MailRepository mailRepository, @NonNull MailInventoryPort mailInventoryPort,
                              @NonNull SendableItemPort sendableItemPort, @NonNull MailPostageService mailPostageService,
                              @NonNull EventPublisher eventPublisher, @NonNull Clock clock) {
        this.mailRepository = mailRepository;
        this.mailInventoryPort = mailInventoryPort;
        this.sendableItemPort = sendableItemPort;
        this.mailPostageService = mailPostageService;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    /**
     * Fait payer les frais de port à l'expéditeur, prend les objets dans son inventaire, envoie la lettre, qui arrive non lue,
     * puis publie un {@link MailReceivedEvent}. Après un refus ou une panne, l'inventaire et le solde n'ont pas changé.
     *
     * @param items objets à joindre, liste vide si aucun
     * @return la lettre envoyée
     * @throws SelfMailException             si l'expéditeur est aussi le destinataire
     * @throws TooManyAttachmentsException   s'il y a plus de {@link Mail#MAX_ATTACHMENTS} objets
     * @throws ItemNotSendableException      si un des objets est interdit dans le courrier
     * @throws AttachedItemsMissingException si un des objets n'est plus dans l'inventaire
     * @throws NotEnoughMoneyForPostageException si l'expéditeur ne peut pas payer les frais de port
     */
    public Mail send(@NonNull PlayerId sender, @NonNull PlayerId recipient, @NonNull MailSubject subject, @NonNull MailBody body,
                     @NonNull List<ItemSnapshot> items) {
        if (sender.equals(recipient)) {
            throw new SelfMailException(sender);
        }
        Mail mail = Mail.create(recipient, new PlayerMailSender(sender), subject, body, clock.instant(), items);
        checkSendable(sender, items);
        mailPostageService.charge(sender, items.size());
        takeItemsAndSaveOrRefund(mail, sender, items);
        return publishReceived(mail);
    }

    /**
     * Envoie une lettre écrite par un membre du staff, signée par le serveur. Les objets suivent les mêmes règles qu'entre
     * joueurs : ils sont pris dans l'inventaire de celui qui écrit. Il ne paie pas de frais de port et peut s'écrire à
     * lui-même.
     *
     * @param writer membre du staff qui écrit, dont le nom n'apparaît pas dans la lettre
     * @param items  objets à joindre, liste vide si aucun
     * @return la lettre envoyée
     * @throws TooManyAttachmentsException   s'il y a plus de {@link Mail#MAX_ATTACHMENTS} objets
     * @throws ItemNotSendableException      si un des objets est interdit dans le courrier
     * @throws AttachedItemsMissingException si un des objets n'est plus dans l'inventaire
     */
    public Mail sendAsStaff(@NonNull PlayerId writer, @NonNull PlayerId recipient, @NonNull MailSubject subject,
                            @NonNull MailBody body, @NonNull List<ItemSnapshot> items) {
        Mail mail = Mail.create(recipient, new SystemMailSender(SystemMailSource.STAFF), subject, body, clock.instant(), items);
        checkSendable(writer, items);
        takeItemsAndSave(mail, writer, items);
        return publishReceived(mail);
    }

    /** @return {@code true} si le joueur peut joindre cet objet à une lettre */
    public boolean canSend(@NonNull ItemSnapshot item) {
        return sendableItemPort.isSendable(item);
    }

    private Mail publishReceived(Mail mail) {
        eventPublisher.publish(new MailReceivedEvent(mail));
        return mail;
    }

    private void checkSendable(PlayerId sender, List<ItemSnapshot> items) {
        if (!items.stream().allMatch(sendableItemPort::isSendable)) {
            throw new ItemNotSendableException();
        }
        if (!mailInventoryPort.hasItems(sender, items)) {
            throw new AttachedItemsMissingException(sender);
        }
    }

    /** Les frais sont déjà payés : si la lettre ne part pas, ils sont rendus. */
    private void takeItemsAndSaveOrRefund(Mail mail, PlayerId sender, List<ItemSnapshot> items) {
        try {
            takeItemsAndSave(mail, sender, items);
        } catch (RuntimeException sendingFailure) {
            mailPostageService.refund(sender, items.size());
            throw sendingFailure;
        }
    }

    /** Si la base est en panne, les objets retournent dans l'inventaire au lieu d'être perdus. */
    private void takeItemsAndSave(Mail mail, PlayerId writer, List<ItemSnapshot> items) {
        mailInventoryPort.take(writer, items);
        try {
            mailRepository.save(mail);
        } catch (RuntimeException saveFailure) {
            items.forEach(item -> mailInventoryPort.give(writer, item));
            throw saveFailure;
        }
    }
}
