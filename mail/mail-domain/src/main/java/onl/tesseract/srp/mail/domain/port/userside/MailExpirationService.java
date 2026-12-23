package onl.tesseract.srp.mail.domain.port.userside;

import lombok.NonNull;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailExpirationReport;
import onl.tesseract.srp.mail.domain.model.MailId;
import onl.tesseract.srp.mail.domain.port.serverside.MailConfigRepository;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Supprime les lettres trop anciennes, lues ou non, quel que soit leur expéditeur. Les objets que le destinataire n'a pas
 * récupérés sont détruits avec la lettre.
 */
public class MailExpirationService {
    private final MailRepository mailRepository;
    private final MailConfigRepository mailConfigRepository;
    private final Clock clock;

    public MailExpirationService(@NonNull MailRepository mailRepository, @NonNull MailConfigRepository mailConfigRepository,
                                 @NonNull Clock clock) {
        this.mailRepository = mailRepository;
        this.mailConfigRepository = mailConfigRepository;
        this.clock = clock;
    }

    /** @return le moment à partir duquel la lettre est supprimée */
    public Instant getExpirationDate(@NonNull Mail mail) {
        return mail.getSentAt().plus(mailConfigRepository.getMailLifetime());
    }

    /**
     * Supprime toutes les lettres expirées. Une lettre dont la suppression échoue n'empêche pas de supprimer les autres : son
     * erreur est dans le bilan, et elle sera reprise au prochain appel.
     */
    public MailExpirationReport deleteExpiredMails() {
        List<RuntimeException> failures = new ArrayList<>();
        int deletedCount = 0;
        for (MailId mailId : mailRepository.findMailIdsSentBefore(clock.instant().minus(mailConfigRepository.getMailLifetime()))) {
            try {
                mailRepository.deleteById(mailId);
                deletedCount++;
            } catch (RuntimeException deletionFailure) {
                failures.add(deletionFailure);
            }
        }
        return new MailExpirationReport(deletedCount, failures);
    }
}
