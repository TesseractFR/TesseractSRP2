package onl.tesseract.srp.player.adapter.serverside.jpa;

import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.cache.MultiIndex;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.adapter.serverside.jpa.entity.MailboxItemEntity;
import onl.tesseract.srp.player.adapter.serverside.jpa.repository.MailboxItemJpaRepository;
import onl.tesseract.srp.player.domain.model.exception.MailboxItemNotFoundException;
import onl.tesseract.srp.player.domain.model.mailbox.MailboxItem;
import onl.tesseract.srp.player.domain.model.mailbox.MailboxItemId;
import onl.tesseract.srp.player.domain.model.mailbox.SerializedItem;
import onl.tesseract.srp.player.domain.port.serverside.MailboxItemRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;

/** Persistance JPA des boîtes aux lettres, avec un cache par identifiant et par joueur. */
@Component
public class MailboxItemRepositoryJpaAdapter extends CachedRepositoryJpaAdapter<MailboxItem, MailboxItemId, MailboxItemEntity, Long>
        implements MailboxItemRepository {

    private static final MultiIndex<PlayerId, MailboxItem> BY_OWNER = MultiIndex.of("byOwner",
            mailboxItem -> List.of(mailboxItem.owner()));

    private final MailboxItemJpaRepository mailboxItemJpaRepository;
    private final MailboxItemMapper mailboxItemMapper;

    public MailboxItemRepositoryJpaAdapter(MailboxItemJpaRepository mailboxItemJpaRepository, MailboxItemMapper mailboxItemMapper) {
        super(mailboxItemJpaRepository, AggregateCache.<MailboxItemId, MailboxItem>builder("mailboxItem")
                .identifiedBy(MailboxItem::id)
                .maximumSize(5_000)
                .expireAfterAccess(Duration.ofHours(1))
                .multiIndex(BY_OWNER)
                .build());
        this.mailboxItemJpaRepository = mailboxItemJpaRepository;
        this.mailboxItemMapper = mailboxItemMapper;
    }

    @Override
    @Transactional
    public MailboxItem create(PlayerId owner, SerializedItem item) {
        MailboxItem mailboxItem = toDomain(mailboxItemJpaRepository.save(mailboxItemMapper.toEntity(owner, item)));
        getCache().put(mailboxItem);
        return mailboxItem;
    }

    /** Le cache ne garde pas l'ordre : les objets sont triés par identifiant, qui suit l'ordre de dépôt. */
    @Override
    public List<MailboxItem> findItemsByOwner(PlayerId owner) {
        return getCache().findAllByIndex(BY_OWNER, owner, player -> mailboxItemJpaRepository
                        .findByPlayerUuidOrderById(player.value()).stream()
                        .map(mailboxItemMapper::toDomain)
                        .toList())
                .stream()
                .sorted(Comparator.comparingLong(mailboxItem -> mailboxItem.id().value()))
                .toList();
    }

    @Override
    protected RuntimeException notFound(MailboxItemId id) {
        return new MailboxItemNotFoundException(id);
    }

    @Override
    protected Long toEntityId(MailboxItemId id) {
        return id.value();
    }

    @Override
    protected MailboxItem toDomain(MailboxItemEntity entity) {
        return mailboxItemMapper.toDomain(entity);
    }

    @Override
    protected MailboxItemEntity toEntity(MailboxItem mailboxItem) {
        return mailboxItemMapper.toEntity(mailboxItem);
    }
}
