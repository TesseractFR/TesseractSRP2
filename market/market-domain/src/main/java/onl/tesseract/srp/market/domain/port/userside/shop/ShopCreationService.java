package onl.tesseract.srp.market.domain.port.userside.shop;

import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.exception.CustomItemNotAllowedInShopException;
import onl.tesseract.srp.market.domain.model.exception.GuildShopNotAllowedException;
import onl.tesseract.srp.market.domain.model.exception.ShopAlreadyExistsException;
import onl.tesseract.srp.market.domain.model.exception.ShopInForeignCampementException;
import onl.tesseract.srp.market.domain.model.exception.ShopInWildernessException;
import onl.tesseract.srp.market.domain.model.exception.ShopLimitReachedException;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopDraft;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.market.domain.model.shop.ShopQuota;
import onl.tesseract.srp.market.domain.model.shop.ShopTerms;
import onl.tesseract.srp.market.domain.model.shop.TerritoryType;
import onl.tesseract.srp.market.domain.port.serverside.CustomItemPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildShopPermissionPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopRepository;
import onl.tesseract.srp.market.domain.port.serverside.shop.TerritoryPort;

/** Fait d'un coffre un shop de campement ou de guilde, selon l'endroit où il est posé et les limites du propriétaire. */
public class ShopCreationService {
    private final ShopRepository shopRepository;
    private final TerritoryPort territoryPort;
    private final GuildShopPermissionPort guildShopPermissionPort;
    private final ShopQuotaService shopQuotaService;
    private final CustomItemPort customItemPort;

    public ShopCreationService(ShopRepository shopRepository, TerritoryPort territoryPort,
                               GuildShopPermissionPort guildShopPermissionPort, ShopQuotaService shopQuotaService,
                               CustomItemPort customItemPort) {
        this.shopRepository = shopRepository;
        this.territoryPort = territoryPort;
        this.guildShopPermissionPort = guildShopPermissionPort;
        this.shopQuotaService = shopQuotaService;
        this.customItemPort = customItemPort;
    }

    /**
     * Fait d'un coffre un shop. Le propriétaire découle de l'emplacement : le joueur dans son propre
     * campement, ou la guilde sur son territoire si le joueur gère ses shops.
     *
     * @return le shop créé
     * @throws CustomItemNotAllowedInShopException si l'item est custom
     * @throws ShopAlreadyExistsException si le coffre est déjà un shop
     * @throws ShopInWildernessException si le coffre est dans la nature
     * @throws ShopInForeignCampementException si le coffre est dans le campement d'un autre joueur
     * @throws GuildShopNotAllowedException si le coffre est sur le territoire d'une guilde dont le joueur ne gère pas les shops
     * @throws ShopLimitReachedException si le propriétaire a atteint son nombre de shops
     */
    public Shop createShop(PlayerId player, ShopLocation location, MaterialName material, ShopTerms terms) {
        if (customItemPort.isCustomMaterial(material)) {
            throw new CustomItemNotAllowedInShopException(material);
        }
        if (shopRepository.findByLocation(location).isPresent()) {
            throw new ShopAlreadyExistsException(location);
        }
        ShopOwner owner = getOwnerAt(player, location);
        ShopQuota quota = shopQuotaService.getQuota(owner);
        if (quota.isReached()) {
            throw new ShopLimitReachedException(owner, quota.maxShops());
        }
        return shopRepository.create(new ShopDraft(owner, location, material, terms));
    }

    private ShopOwner getOwnerAt(PlayerId player, ShopLocation location) {
        ChunkCoord chunk = location.toChunkCoord();
        TerritoryType territoryType = territoryPort.findTerritoryType(chunk)
                .orElseThrow(() -> new ShopInWildernessException(player, location));
        return switch (territoryType) {
            case CAMPEMENT -> territoryPort.findCampementOwner(chunk)
                    .filter(player::equals)
                    .map(PlayerShopOwner::new)
                    .orElseThrow(() -> new ShopInForeignCampementException(player, location));
            case GUILD -> territoryPort.findGuild(chunk)
                    .filter(guildId -> guildShopPermissionPort.canManageShops(guildId, player))
                    .map(GuildShopOwner::new)
                    .orElseThrow(() -> new GuildShopNotAllowedException(player, location));
        };
    }
}
