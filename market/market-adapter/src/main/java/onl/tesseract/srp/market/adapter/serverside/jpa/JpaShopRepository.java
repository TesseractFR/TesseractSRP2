package onl.tesseract.srp.market.adapter.serverside.jpa;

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

/** Persiste les shops dans la table {@code t_market_shops}. */
@Component
public class JpaShopRepository implements ShopRepository {

    private final ShopJpaRepository shopJpaRepository;
    private final ShopMapper shopMapper;

    public JpaShopRepository(ShopJpaRepository shopJpaRepository, ShopMapper shopMapper) {
        this.shopJpaRepository = shopJpaRepository;
        this.shopMapper = shopMapper;
    }

    @Override
    @Transactional
    public Shop create(ShopDraft draft) {
        return shopMapper.toDomain(shopJpaRepository.save(shopMapper.toEntity(draft)));
    }

    @Override
    @Transactional
    public void save(Shop shop) {
        ShopEntity entity = shopJpaRepository.findById(shop.getId().value())
                .orElseThrow(() -> new ShopNotFoundException(shop.getId()));
        shopMapper.copyTerms(shop.getTerms(), entity);
        shopJpaRepository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Shop getById(ShopId shopId) {
        return shopJpaRepository.findById(shopId.value())
                .map(shopMapper::toDomain)
                .orElseThrow(() -> new ShopNotFoundException(shopId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Shop> findByLocation(ShopLocation location) {
        return shopJpaRepository.findByWorldAndXAndYAndZ(location.world(), location.x(), location.y(), location.z())
                .map(shopMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Shop> findAll() {
        return shopJpaRepository.findAll().stream().map(shopMapper::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public int countByOwner(ShopOwner owner) {
        return switch (owner) {
            case PlayerShopOwner(PlayerId player) -> shopJpaRepository.countByOwnerPlayerUuid(player.value().toString());
            case GuildShopOwner(GuildId guildId) -> shopJpaRepository.countByOwnerGuildUuid(guildId.value().toString());
        };
    }

    @Override
    @Transactional
    public void delete(ShopId shopId) {
        shopJpaRepository.deleteById(shopId.value());
    }
}
