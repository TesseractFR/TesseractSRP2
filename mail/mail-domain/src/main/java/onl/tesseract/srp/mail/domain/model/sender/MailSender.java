package onl.tesseract.srp.mail.domain.model.sender;

/** Expéditeur d'une lettre. Pour l'instant seul un joueur écrit ; le serveur s'ajoutera pour le courrier système. */
public sealed interface MailSender permits PlayerMailSender {
}
