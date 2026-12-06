package onl.tesseract.srp.market.adapter.serverside.jpa;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.adapter.serverside.jpa.entity.ShopEntity;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopDraft;
import onl.tesseract.srp.market.domain.model.shop.ShopId;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.market.domain.model.shop.ShopTerms;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Convertit les shops du domaine en entités JPA et inversement. */
@Component
public class ShopMapper {

    /** @return l'entité d'un shop neuf, sans identifiant, que la base complète à l'insertion */
    public ShopEntity toEntity(ShopDraft draft) {
        ShopEntity entity = new ShopEntity();
        switch (draft.owner()) {
            case PlayerShopOwner(PlayerId player) -> entity.setOwnerPlayerUuid(player.value().toString());
            case GuildShopOwner(GuildId guildId) -> entity.setOwnerGuildUuid(guildId.value().toString());
        }
        entity.setWorld(draft.location().world());
        entity.setX(draft.location().x());
        entity.setY(draft.location().y());
        entity.setZ(draft.location().z());
        entity.setMaterial(draft.material().value());
        copyTerms(draft.terms(), entity);
        return entity;
    }

    /** Recopie dans l'entité ce que le domaine peut modifier : le mode et le prix du shop. */
    public void copyTerms(ShopTerms terms, ShopEntity entity) {
        entity.setMode(terms.mode());
        entity.setUnitPrice(terms.unitPrice().value().intValueExact());
    }

    public Shop toDomain(ShopEntity entity) {
        ShopOwner owner = entity.getOwnerPlayerUuid() != null
                ? new PlayerShopOwner(new PlayerId(UUID.fromString(entity.getOwnerPlayerUuid())))
                : new GuildShopOwner(new GuildId(UUID.fromString(entity.getOwnerGuildUuid())));
        return new Shop(new ShopId(entity.getId()), owner, new ShopLocation(entity.getWorld(), entity.getX(), entity.getY(), entity.getZ()),
                new MaterialName(entity.getMaterial()), new ShopTerms(entity.getMode(), MoneyValue.of(entity.getUnitPrice())));
    }
}
