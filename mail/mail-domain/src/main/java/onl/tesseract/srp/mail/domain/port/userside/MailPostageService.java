package onl.tesseract.srp.mail.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.domain.model.exception.NotEnoughMoneyForPostageException;
import onl.tesseract.srp.mail.domain.port.serverside.MailConfigRepository;
import onl.tesseract.srp.mail.domain.port.serverside.PostagePaymentPort;

/** Calcule et encaisse les frais de port d'une lettre : un prix fixe par pile d'objets jointe. */
public class MailPostageService {
    private final MailConfigRepository mailConfigRepository;
    private final PostagePaymentPort postagePaymentPort;

    public MailPostageService(@NonNull MailConfigRepository mailConfigRepository, @NonNull PostagePaymentPort postagePaymentPort) {
        this.mailConfigRepository = mailConfigRepository;
        this.postagePaymentPort = postagePaymentPort;
    }

    /** @return les frais de port d'une lettre d'un joueur qui porte ce nombre de piles, zéro sans objet */
    public MoneyValue getPostage(int attachmentCount) {
        return mailConfigRepository.getPostagePerAttachment().multiply(MoneyValue.of(attachmentCount));
    }

    /**
     * Fait payer au joueur l'envoi de ce nombre de piles.
     *
     * @throws NotEnoughMoneyForPostageException si le joueur n'a pas assez de lys, rien n'est alors débité
     */
    void charge(PlayerId player, int attachmentCount) {
        MoneyValue postage = getPostage(attachmentCount);
        if (isPayable(postage)) {
            postagePaymentPort.withdraw(player, postage);
        }
    }

    /** Annule {@link #charge} pour une lettre qui n'est pas partie. */
    void refund(PlayerId player, int attachmentCount) {
        MoneyValue postage = getPostage(attachmentCount);
        if (isPayable(postage)) {
            postagePaymentPort.refund(player, postage);
        }
    }

    private static boolean isPayable(MoneyValue postage) {
        return postage.value().signum() > 0;
    }
}
