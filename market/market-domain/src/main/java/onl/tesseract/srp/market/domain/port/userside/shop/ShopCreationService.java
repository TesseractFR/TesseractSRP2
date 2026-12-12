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
import onl.tesseract.srp.market.domain.model.shop.ShopLimit;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.market.domain.model.shop.ShopTerms;
import onl.tesseract.srp.market.domain.model.shop.TerritoryType;
import onl.tesseract.srp.market.domain.port.serverside.CustomItemPort;
import onl.tesseract.srp.market.domain.port.serverside.PlayerRankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildRankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildShopPermissionPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopLimitConfigPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopRepository;
import onl.tesseract.srp.market.domain.port.serverside.shop.TerritoryPort;

import java.util.Optional;

/** Fait d'un coffre un shop de campement ou de guilde, selon l'endroit où il est posé et les limites du propriétaire. */
public class ShopCreationService {
    private final ShopRepository shopRepository;
    private final TerritoryPort territoryPort;
    private final GuildShopPermissionPort guildShopPermissionPort;
    private final PlayerRankPort playerRankPort;
    private final GuildRankPort guildRankPort;
    private final ShopLimitConfigPort shopLimitConfigPort;
    private final CustomItemPort customItemPort;

    public ShopCreationService(ShopRepository shopRepository, TerritoryPort territoryPort,
                               GuildShopPermissionPort guildShopPermissionPort, PlayerRankPort playerRankPort,
                               GuildRankPort guildRankPort, ShopLimitConfigPort shopLimitConfigPort, CustomItemPort customItemPort) {
        this.shopRepository = shopRepository;
        this.territoryPort = territoryPort;
        this.guildShopPermissionPort = guildShopPermissionPort;
        this.playerRankPort = playerRankPort;
        this.guildRankPort = guildRankPort;
        this.shopLimitConfigPort = shopLimitConfigPort;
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
        ShopLimit shopLimit = getShopLimit(owner);
        ShopLimit ownedShops = new ShopLimit(shopRepository.countByOwner(owner));
        if (!shopLimit.isAboveThan(ownedShops)) {
            throw new ShopLimitReachedException(owner, shopLimit.value());
        }
        return shopRepository.create(new ShopDraft(owner, location, material, terms));
    }

    /**
     * Un joueur a droit aux shops de son grade, une guilde à ceux de son rang. Un grade ou un rang absent de la
     * configuration n'a droit à aucun shop.
     */
    private ShopLimit getShopLimit(ShopOwner owner) {
        Optional<ShopLimit> shopLimit = switch (owner) {
            case PlayerShopOwner(PlayerId ownerPlayer) ->
                    shopLimitConfigPort.findPlayerShopLimit(playerRankPort.getPlayerGrade(ownerPlayer));
            case GuildShopOwner(GuildId guildId) -> shopLimitConfigPort.findGuildShopLimit(guildRankPort.getGuildRank(guildId));
        };
        return shopLimit.orElse(ShopLimit.NONE);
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
