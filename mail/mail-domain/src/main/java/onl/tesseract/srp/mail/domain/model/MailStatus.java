package onl.tesseract.srp.mail.domain.model;

/** État de lecture d'une lettre. */
public enum MailStatus {
    /** Le destinataire ne l'a pas encore ouverte. */
    UNREAD,
    /** Le destinataire l'a ouverte au moins une fois. */
    READ
}
