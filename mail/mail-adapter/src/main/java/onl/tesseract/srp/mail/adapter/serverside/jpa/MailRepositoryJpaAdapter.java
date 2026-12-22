package onl.tesseract.srp.mail.adapter.serverside.jpa;

import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.mail.adapter.serverside.jpa.entity.MailEntity;
import onl.tesseract.srp.mail.adapter.serverside.jpa.repository.MailJpaRepository;
import onl.tesseract.srp.mail.domain.model.Mail;
import onl.tesseract.srp.mail.domain.model.MailId;
import onl.tesseract.srp.mail.domain.model.exception.MailNotFoundException;
import onl.tesseract.srp.mail.domain.port.serverside.MailRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Persiste les lettres dans la table {@code t_mails}, avec un cache par identifiant.
 * Les lettres en cache sont partagées : toute modification doit être suivie d'un {@link #save}.
 */
@Component
public class MailRepositoryJpaAdapter extends CachedRepositoryJpaAdapter<Mail, MailId, MailEntity, UUID>
        implements MailRepository {

    private final MailJpaRepository mailJpaRepository;
    private final MailMapper mailMapper;

    public MailRepositoryJpaAdapter(MailJpaRepository mailJpaRepository, MailMapper mailMapper) {
        super(mailJpaRepository, AggregateCache.<MailId, Mail>builder("mail")
                .identifiedBy(Mail::getId)
                .maximumSize(10_000)
                .build());
        this.mailJpaRepository = mailJpaRepository;
        this.mailMapper = mailMapper;
    }

    @Override
    public List<Mail> findMailsByRecipient(PlayerId recipient) {
        return mailJpaRepository.findByRecipientUuidOrderBySentAtDesc(recipient.value()).stream()
                .map(mailMapper::toDomain)
                .toList();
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
