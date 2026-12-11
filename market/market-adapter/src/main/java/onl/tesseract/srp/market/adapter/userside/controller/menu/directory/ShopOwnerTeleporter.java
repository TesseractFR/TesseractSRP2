package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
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

    public ShopOwnerTeleporter(CampementService campementService, GuildService guildService, TeleportationService teleportationService) {
        this.campementService = campementService;
        this.guildService = guildService;
        this.teleportationService = teleportationService;
    }

    /** Délègue au module territory, qui vérifie le spawn et prévient le joueur s'il n'y en a pas. */
    public void teleport(Player player, ShopOwner owner) {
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
