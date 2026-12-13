package onl.tesseract.srp.market.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.serverside.jpa.entity.RetrievalItemEntity;
import onl.tesseract.srp.market.adapter.serverside.jpa.repository.RetrievalItemJpaRepository;
import onl.tesseract.srp.market.domain.model.auction.AuctionItem;
import onl.tesseract.srp.market.domain.model.auction.RetrievalItem;
import onl.tesseract.srp.market.domain.model.auction.RetrievalItemId;
import onl.tesseract.srp.market.domain.model.exception.RetrievalItemNotFoundException;
import onl.tesseract.srp.market.domain.port.serverside.auction.RetrievalBoxRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Persiste les boîtes de retrait dans la table {@code t_market_retrieval_items}. */
@Component
public class JpaRetrievalBoxRepository implements RetrievalBoxRepository {

    private final RetrievalItemJpaRepository retrievalItemJpaRepository;
    private final AuctionItemMapper auctionItemMapper;

    public JpaRetrievalBoxRepository(RetrievalItemJpaRepository retrievalItemJpaRepository, AuctionItemMapper auctionItemMapper) {
        this.retrievalItemJpaRepository = retrievalItemJpaRepository;
        this.auctionItemMapper = auctionItemMapper;
    }

    @Override
    @Transactional
    public void add(PlayerId owner, AuctionItem item) {
        RetrievalItemEntity entity = new RetrievalItemEntity();
        entity.setOwnerUuid(owner.value().toString());
        entity.setItem(auctionItemMapper.toEmbeddable(item));
        retrievalItemJpaRepository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public RetrievalItem getById(RetrievalItemId itemId) {
        return retrievalItemJpaRepository.findById(itemId.value())
                .map(this::toDomain)
                .orElseThrow(() -> new RetrievalItemNotFoundException(itemId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RetrievalItem> findItemsByOwner(PlayerId owner) {
        return retrievalItemJpaRepository.findByOwnerUuidOrderById(owner.value().toString()).stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional
    public void delete(RetrievalItemId itemId) {
        retrievalItemJpaRepository.deleteById(itemId.value());
    }

    private RetrievalItem toDomain(RetrievalItemEntity entity) {
        return new RetrievalItem(new RetrievalItemId(entity.getId()), new PlayerId(UUID.fromString(entity.getOwnerUuid())),
                auctionItemMapper.toDomain(entity.getItem()));
    }
}
