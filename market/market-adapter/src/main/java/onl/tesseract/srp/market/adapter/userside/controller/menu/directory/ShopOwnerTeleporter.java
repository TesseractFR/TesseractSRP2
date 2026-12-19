package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import onl.tesseract.srp.common.adapter.mapper.ChunkCoordMapper;
import onl.tesseract.srp.common.domain.model.ChunkCoord;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.teleportation.domain.port.userside.TeleportationService;
import onl.tesseract.srp.territory.domain.port.userside.campement.CampementService;
import onl.tesseract.srp.territory.domain.port.userside.guild.GuildService;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/** Téléporte un joueur au spawn du campement ou de la guilde qui possède des shops, par les services du module territory. */
@Component
public class ShopOwnerTeleporter {
    private final CampementService campementService;
    private final GuildService guildService;
    private final TeleportationService teleportationService;
    private final ShopWaypoint shopWaypoint;
    private final MarketMessageFormatter marketMessageFormatter;

    public ShopOwnerTeleporter(CampementService campementService, GuildService guildService, TeleportationService teleportationService,
                               ShopWaypoint shopWaypoint, MarketMessageFormatter marketMessageFormatter) {
        this.campementService = campementService;
        this.guildService = guildService;
        this.teleportationService = teleportationService;
        this.shopWaypoint = shopWaypoint;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    /**
     * Téléporte au spawn du lieu du shop, sauf si le joueur s'y trouve déjà, pose le repère du coffre dans la locator
     * bar du joueur et le lui signale.
     */
    public void teleportToShop(Player player, Shop shop) {
        if (isOnOwnerTerritory(player, shop.getOwner())) {
            player.closeInventory();
        } else {
            teleport(player, shop.getOwner());
        }
        shopWaypoint.show(player, shop.getLocation());
        player.sendMessage(marketMessageFormatter.formatShopWaypointShown(shop.getLocation(), ShopWaypoint.LIFETIME));
    }

    /** @return {@code true} si le joueur se tient dans le campement ou la guilde de ce propriétaire */
    private boolean isOnOwnerTerritory(Player player, ShopOwner owner) {
        ChunkCoord chunk = ChunkCoordMapper.toChunkCoord(player.getLocation());
        return switch (owner) {
            case PlayerShopOwner(PlayerId ownerPlayer) -> Optional.ofNullable(campementService.getByChunk(chunk))
                    .filter(campement -> campement.getOwnerID().equals(ownerPlayer.value()))
                    .isPresent();
            case GuildShopOwner guildOwner -> Optional.ofNullable(guildService.getByChunk(chunk))
                    .filter(guild -> guild.getId().equals(guildOwner.guildId().value()))
                    .isPresent();
        };
    }

    /** Délègue au module territory, qui vérifie le spawn et prévient le joueur s'il n'y en a pas. */
    private void teleport(Player player, ShopOwner owner) {
        UUID playerId = player.getUniqueId();
        switch (owner) {
            case PlayerShopOwner(PlayerId ownerPlayer) -> {
                UUID campementOwner = ownerPlayer.value();
                Optional.ofNullable(campementService.resolveSpawnDestination(playerId, campementOwner))
                        .ifPresent(destination -> teleportationService.teleport(new PlayerId(playerId), destination,
                                () -> campementService.notifyTeleported(playerId, campementOwner)));
            }
            case GuildShopOwner guildOwner -> Optional.ofNullable(guildService.getById(guildOwner.guildId().value())).ifPresent(guild ->
                    Optional.ofNullable(guildService.resolveSpawnDestination(playerId, guild))
                            .ifPresent(destination -> teleportationService.teleport(new PlayerId(playerId), destination,
                                    () -> guildService.notifyTeleported(playerId, guild))));
        }
        player.closeInventory();
    }
}
