package onl.tesseract.srp.market.adapter.serverside.jpa;

import onl.tesseract.srp.common.adapter.serverside.cache.AggregateCache;
import onl.tesseract.srp.common.adapter.serverside.cache.UniqueIndex;
import onl.tesseract.srp.common.adapter.serverside.jpa.CachedRepositoryJpaAdapter;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.serverside.jpa.entity.ShopEntity;
import onl.tesseract.srp.market.adapter.serverside.jpa.repository.ShopJpaRepository;
import onl.tesseract.srp.market.domain.model.exception.ShopNotFoundException;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopDraft;
import onl.tesseract.srp.market.domain.model.shop.ShopId;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Persiste les shops dans la table {@code t_market_shops}, avec un cache par identifiant et par coffre.
 * Les shops en cache sont partagés : toute modification doit être suivie d'un {@link #save}.
 */
@Component
public class ShopRepositoryJpaAdapter extends CachedRepositoryJpaAdapter<Shop, ShopId, ShopEntity, Long>
        implements ShopRepository {

    private static final UniqueIndex<ShopLocation, Shop> BY_LOCATION = UniqueIndex.of("byLocation",
            shop -> List.of(shop.getLocation()));

    private final ShopJpaRepository shopJpaRepository;
    private final ShopMapper shopMapper;

    public ShopRepositoryJpaAdapter(ShopJpaRepository shopJpaRepository, ShopMapper shopMapper) {
        super(shopJpaRepository, AggregateCache.<ShopId, Shop>builder("shop")
                .identifiedBy(Shop::getId)
                .maximumSize(5_000)
                .uniqueIndex(BY_LOCATION)
                .build());
        this.shopJpaRepository = shopJpaRepository;
        this.shopMapper = shopMapper;
    }

    @Override
    @Transactional
    public Shop create(ShopDraft draft) {
        Shop shop = shopMapper.toDomain(shopJpaRepository.save(shopMapper.toEntity(draft)));
        getCache().put(shop);
        return shop;
    }

    /**
     * Enregistre les conditions du shop, puis le place dans le cache.
     *
     * @throws ShopNotFoundException si le shop a été supprimé entre-temps
     */
    @Override
    @Transactional
    public Shop save(Shop shop) {
        return super.save(shop);
    }

    /**
     * Lu à chaque interaction avec un coffre : l'absence de shop est aussi mise en cache.
     */
    @Override
    public Optional<Shop> findByLocation(ShopLocation location) {
        return getCache().findByIndex(BY_LOCATION, location, chest -> shopJpaRepository
                .findByWorldAndXAndYAndZ(chest.world(), chest.x(), chest.y(), chest.z())
                .map(this::findCachedOrBuild));
    }

    /**
     * Lit tous les shops en base, mais rend les instances déjà en cache plutôt que d'en créer de nouvelles.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Shop> findAll() {
        return shopJpaRepository.findAll().stream().map(this::findCachedOrBuild).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public int countByOwner(ShopOwner owner) {
        return switch (owner) {
            case PlayerShopOwner(PlayerId player) -> shopJpaRepository.countByOwnerPlayerUuid(player.value());
            case GuildShopOwner(GuildId guildId) -> shopJpaRepository.countByOwnerGuildUuid(guildId.value());
        };
    }

    @Override
    protected RuntimeException notFound(ShopId id) {
        return new ShopNotFoundException(id);
    }

    @Override
    protected Long toEntityId(ShopId id) {
        return id.value();
    }

    @Override
    protected Shop toDomain(ShopEntity entity) {
        return shopMapper.toDomain(entity);
    }

    /**
     * Relit l'entité en base et n'y recopie que ce que le domaine peut modifier : le mode et le prix.
     *
     * @throws ShopNotFoundException si le shop a été supprimé entre-temps
     */
    @Override
    protected ShopEntity toEntity(Shop shop) {
        ShopEntity entity = shopJpaRepository.findById(shop.getId().value())
                .orElseThrow(() -> new ShopNotFoundException(shop.getId()));
        shopMapper.copyTerms(shop.getTerms(), entity);
        return entity;
    }

    /**
     * Shop en cache pour cette entité, sinon reconstitué depuis l'entité et mis en cache.
     */
    private Shop findCachedOrBuild(ShopEntity entity) {
        return getCache().find(new ShopId(entity.getId()), id -> Optional.of(toDomain(entity)))
                .orElseGet(() -> toDomain(entity));
    }
}
