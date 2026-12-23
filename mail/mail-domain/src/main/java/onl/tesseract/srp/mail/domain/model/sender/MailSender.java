package onl.tesseract.srp.mail.domain.model.sender;

/** Expéditeur d'une lettre : un joueur, ou le serveur pour le courrier système. */
public sealed interface MailSender permits PlayerMailSender, SystemMailSender {
}
