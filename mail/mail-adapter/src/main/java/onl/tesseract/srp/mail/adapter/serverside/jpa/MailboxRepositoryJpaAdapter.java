package onl.tesseract.srp.mail.adapter.serverside.jpa;

import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.cache.UniqueIndex;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.world.WorldName;
import onl.tesseract.srp.mail.adapter.serverside.jpa.entity.MailboxEntity;
import onl.tesseract.srp.mail.adapter.serverside.jpa.repository.MailboxJpaRepository;
import onl.tesseract.srp.mail.domain.model.exception.MailboxNotFoundException;
import onl.tesseract.srp.mail.domain.model.mailbox.Mailbox;
import onl.tesseract.srp.mail.domain.model.mailbox.MailboxLocation;
import onl.tesseract.srp.mail.domain.port.serverside.MailboxRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Persiste les boîtes aux lettres dans la table {@code t_mailboxes}, avec un cache par propriétaire et par bloc. */
@Component
public class MailboxRepositoryJpaAdapter extends CachedRepositoryJpaAdapter<Mailbox, PlayerId, MailboxEntity, UUID>
        implements MailboxRepository {

    private static final UniqueIndex<MailboxLocation, Mailbox> BY_LOCATION = UniqueIndex.of("byLocation",
            mailbox -> List.of(mailbox.location()));

    private final MailboxJpaRepository mailboxJpaRepository;

    public MailboxRepositoryJpaAdapter(MailboxJpaRepository mailboxJpaRepository) {
        super(mailboxJpaRepository, AggregateCache.<PlayerId, Mailbox>builder("mailbox")
                .identifiedBy(Mailbox::owner)
                .uniqueIndex(BY_LOCATION)
                .build());
        this.mailboxJpaRepository = mailboxJpaRepository;
    }

    @Override
    public Optional<Mailbox> findMailboxByLocation(MailboxLocation location) {
        return getCache().findByIndex(BY_LOCATION, location, block -> mailboxJpaRepository
                .findByWorldAndXAndYAndZ(block.world().value(), block.x(), block.y(), block.z())
                .map(this::toDomain));
    }

    @Override
    protected RuntimeException notFound(PlayerId owner) {
        return new MailboxNotFoundException(owner);
    }

    @Override
    protected UUID toEntityId(PlayerId owner) {
        return owner.value();
    }

    @Override
    protected Mailbox toDomain(MailboxEntity entity) {
        return new Mailbox(new PlayerId(entity.getOwnerUuid()),
                new MailboxLocation(new WorldName(entity.getWorld()), entity.getX(), entity.getY(), entity.getZ()));
    }

    @Override
    protected MailboxEntity toEntity(Mailbox mailbox) {
        MailboxEntity entity = new MailboxEntity();
        entity.setOwnerUuid(mailbox.owner().value());
        entity.setWorld(mailbox.location().world().value());
        entity.setX(mailbox.location().x());
        entity.setY(mailbox.location().y());
        entity.setZ(mailbox.location().z());
        return entity;
    }
}
