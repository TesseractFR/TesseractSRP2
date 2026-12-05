package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.teleportation.domain.port.userside.TeleportationService;
import onl.tesseract.srp.territory.domain.model.guild.Guild;
import onl.tesseract.srp.territory.domain.port.userside.campement.CampementService;
import onl.tesseract.srp.territory.domain.port.userside.guild.GuildService;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.Optional;
import java.util.UUID;

/**
 * Ce que l'annuaire affiche d'un propriétaire de shops (nom, titre, icône) et la téléportation à son spawn, en passant
 * par les services du module territory.
 */
@org.springframework.stereotype.Component
public class ShopOwnerNavigation {
    private final CampementService campementService;
    private final GuildService guildService;
    private final TeleportationService teleportationService;

    public ShopOwnerNavigation(CampementService campementService, GuildService guildService, TeleportationService teleportationService) {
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
            case GuildShopOwner guildOwner -> findGuild(guildOwner).ifPresent(guild ->
                    Optional.ofNullable(guildService.resolveSpawnDestination(playerId, guild))
                            .ifPresent(destination -> teleportationService.teleport(new PlayerId(playerId), destination,
                                    () -> guildService.notifyTeleported(playerId, guild))));
        }
        player.closeInventory();
    }

    /** @return la tête du joueur pour un campement, une bannière pour une guilde */
    public ItemStack createOwnerBaseIcon(ShopOwner owner) {
        return switch (owner) {
            case PlayerShopOwner(PlayerId ownerPlayer) -> {
                ItemStack head = new ItemStack(Material.PLAYER_HEAD);
                head.editMeta(SkullMeta.class, meta -> meta.setOwningPlayer(Bukkit.getOfflinePlayer(ownerPlayer.value())));
                yield head;
            }
            case GuildShopOwner _ -> new ItemStack(Material.WHITE_BANNER);
        };
    }

    /** @return « Campement de … » ou « Guilde … », en or */
    public Component formatOwnerTitle(ShopOwner owner) {
        return switch (owner) {
            case PlayerShopOwner _ -> Component.text("Campement de " + getOwnerName(owner), NamedTextColor.GOLD);
            case GuildShopOwner _ -> Component.text("Guilde " + getOwnerName(owner), NamedTextColor.GOLD);
        };
    }

    /** @return le nom du joueur ou de la guilde, « ? » s'il est inconnu */
    public String getOwnerName(ShopOwner owner) {
        return switch (owner) {
            case PlayerShopOwner(PlayerId ownerPlayer) -> Optional.ofNullable(Bukkit.getOfflinePlayer(ownerPlayer.value()).getName())
                    .orElse("?");
            case GuildShopOwner guildOwner -> findGuild(guildOwner).map(Guild::getName).orElse("?");
        };
    }

    private Optional<Guild> findGuild(GuildShopOwner owner) {
        return guildService.getAllGuilds().stream()
                .filter(guild -> guild.getId().equals(owner.guildId().value()))
                .findFirst();
    }
}
