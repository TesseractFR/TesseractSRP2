package onl.tesseract.srp.mail.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailId;
import onl.tesseract.srp.mail.domain.model.attachment.MailAttachment;
import onl.tesseract.srp.mail.domain.model.attachment.MailAttachmentId;
import onl.tesseract.srp.mail.domain.model.exception.MailAttachmentNotFoundException;
import onl.tesseract.srp.mail.domain.model.exception.MailNotFoundException;
import onl.tesseract.srp.mail.domain.model.exception.MailNotOwnedException;
import onl.tesseract.srp.mail.domain.model.exception.NotEnoughInventorySpaceException;
import onl.tesseract.srp.mail.domain.port.serverside.MailInventoryPort;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;

/**
 * Donne au destinataire les objets joints à ses lettres. Un objet quitte toujours la lettre enregistrée avant d'arriver
 * dans l'inventaire : une panne entre les deux ne peut pas le dupliquer.
 */
public class MailAttachmentClaimService {
    private final MailRepository mailRepository;
    private final MailInventoryPort mailInventoryPort;

    public MailAttachmentClaimService(@NonNull MailRepository mailRepository, @NonNull MailInventoryPort mailInventoryPort) {
        this.mailRepository = mailRepository;
        this.mailInventoryPort = mailInventoryPort;
    }

    /**
     * Donne un objet au joueur et le retire de la lettre.
     *
     * @return la lettre, sans l'objet donné
     * @throws MailNotFoundException            si la lettre n'existe plus
     * @throws MailNotOwnedException            si la lettre est adressée à un autre joueur
     * @throws MailAttachmentNotFoundException  si l'objet a déjà été récupéré
     * @throws NotEnoughInventorySpaceException si l'inventaire n'a pas la place : l'objet reste dans la lettre
     */
    public Mail claim(@NonNull PlayerId player, @NonNull MailId mailId, @NonNull MailAttachmentId attachmentId) {
        Mail mail = mailRepository.getById(mailId);
        mail.checkAddressedTo(player);
        MailAttachment attachment = mail.getAttachment(attachmentId);
        if (!mailInventoryPort.hasSpaceFor(player, attachment.item())) {
            throw new NotEnoughInventorySpaceException(player);
        }
        give(player, mail, attachment);
        return mail;
    }

    /**
     * Donne au joueur les objets d'une lettre qui rentrent dans son inventaire.
     *
     * @return la lettre, avec les objets qui n'avaient pas la place
     * @throws MailNotFoundException si la lettre n'existe plus
     * @throws MailNotOwnedException si la lettre est adressée à un autre joueur
     */
    public Mail claimAll(@NonNull PlayerId player, @NonNull MailId mailId) {
        Mail mail = mailRepository.getById(mailId);
        mail.checkAddressedTo(player);
        giveFittingAttachments(player, mail);
        return mail;
    }

    /**
     * Donne au joueur les objets de toutes ses lettres qui rentrent dans son inventaire.
     *
     * @return nombre de piles données
     */
    public int claimAll(@NonNull PlayerId player) {
        return mailRepository.findMailsByRecipient(player).stream()
                .mapToInt(mail -> giveFittingAttachments(player, mail))
                .sum();
    }

    /** La place est vérifiée objet par objet : chaque objet donné réduit celle qui reste. */
    private int giveFittingAttachments(PlayerId player, Mail mail) {
        int givenCount = 0;
        for (MailAttachment attachment : mail.getAttachments()) {
            if (mailInventoryPort.hasSpaceFor(player, attachment.item())) {
                give(player, mail, attachment);
                givenCount++;
            }
        }
        return givenCount;
    }

    private void give(PlayerId player, Mail mail, MailAttachment attachment) {
        mail.removeAttachment(attachment.id());
        saveOrPutBack(mail, attachment);
        mailInventoryPort.give(player, attachment.item());
    }

    /** La lettre en cache est partagée : sans l'objet, le prochain enregistrement l'effacerait aussi de la base. */
    private void saveOrPutBack(Mail mail, MailAttachment attachment) {
        try {
            mailRepository.save(mail);
        } catch (RuntimeException saveFailure) {
            mail.putBackAttachment(attachment);
            throw saveFailure;
        }
    }
}
