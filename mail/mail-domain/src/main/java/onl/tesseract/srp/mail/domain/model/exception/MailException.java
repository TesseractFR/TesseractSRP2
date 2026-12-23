package onl.tesseract.srp.mail.domain.model.exception;

/**
 * Racine des refus métier du module courrier. La hiérarchie est scellée pour que les adapters
 * qui traduisent ces exceptions en message soient forcés par le compilateur de traiter chaque cas.
 */
public abstract sealed class MailException extends RuntimeException
        permits InvalidMailSubjectException,
        InvalidMailBodyException,
        MailNotFoundException,
        SelfMailException,
        MailNotOwnedException,
        MailboxNotFoundException,
        MailboxOutsideCampementException,
        MailboxAlreadyPlacedException,
        MailboxNotOwnedException,
        TooManyAttachmentsException,
        ItemNotSendableException,
        AttachedItemsMissingException,
        MailAttachmentNotFoundException,
        NotEnoughInventorySpaceException,
        MailHasUnclaimedAttachmentsException,
        NotEnoughMoneyForPostageException {

    protected MailException(String message) {
        super(message);
    }
}
