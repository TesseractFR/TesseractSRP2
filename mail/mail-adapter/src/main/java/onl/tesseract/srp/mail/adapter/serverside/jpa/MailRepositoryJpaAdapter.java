package onl.tesseract.srp.mail.adapter.serverside.jpa;

import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.cache.MultiIndex;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.serverside.jpa.entity.MailEntity;
import onl.tesseract.srp.mail.adapter.serverside.jpa.repository.MailJpaRepository;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailId;
import onl.tesseract.srp.mail.domain.model.exception.MailNotFoundException;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Persiste les lettres dans les tables {@code t_mails} et {@code t_mail_attachments}, avec un cache par identifiant et par destinataire.
 * Les lettres en cache sont partagées : toute modification doit être suivie d'un {@link #save}.
 */
@Component
public class MailRepositoryJpaAdapter extends CachedRepositoryJpaAdapter<Mail, MailId, MailEntity, UUID>
        implements MailRepository {

    private static final MultiIndex<PlayerId, Mail> BY_RECIPIENT = MultiIndex.of("byRecipient",
            mail -> List.of(mail.getRecipient()));

    private final MailJpaRepository mailJpaRepository;
    private final MailMapper mailMapper;

    public MailRepositoryJpaAdapter(MailJpaRepository mailJpaRepository, MailMapper mailMapper) {
        super(mailJpaRepository, AggregateCache.<MailId, Mail>builder("mail")
                .identifiedBy(Mail::getId)
                .maximumSize(10_000)
                .multiIndex(BY_RECIPIENT)
                .build());
        this.mailJpaRepository = mailJpaRepository;
        this.mailMapper = mailMapper;
    }

    /**
     * Lettres du joueur, depuis le cache si la liste y est complète. Le cache ne gardant pas l'ordre,
     * elles sont triées ici par date d'envoi.
     */
    @Override
    public List<Mail> findMailsByRecipient(PlayerId recipient) {
        return getCache().findAllByIndex(BY_RECIPIENT, recipient, player -> mailJpaRepository.findByRecipientUuid(player.value())
                        .stream()
                        .map(mailMapper::toDomain)
                        .toList())
                .stream()
                .sorted(Comparator.comparing(Mail::getSentAt).reversed())
                .toList();
    }

    @Override
    public List<MailId> findMailIdsSentBefore(Instant instant) {
        return mailJpaRepository.findIdsSentBefore(instant).stream().map(MailId::new).toList();
    }

    @Override
    protected RuntimeException notFound(MailId id) {
        return new MailNotFoundException(id);
    }

    @Override
    protected UUID toEntityId(MailId id) {
        return id.value();
    }

    @Override
    protected Mail toDomain(MailEntity entity) {
        return mailMapper.toDomain(entity);
    }

    @Override
    protected MailEntity toEntity(Mail mail) {
        return mailMapper.toEntity(mail);
    }
}
