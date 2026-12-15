package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.territory.domain.model.guild.Guild;
import onl.tesseract.srp.territory.domain.port.userside.guild.GuildService;
import org.bukkit.Bukkit;

import java.util.Optional;

/** Ce que l'annuaire affiche d'un propriétaire de shops : son nom et le titre de son lieu. */
@org.springframework.stereotype.Component
public class ShopOwnerDisplay {
    private final GuildService guildService;

    public ShopOwnerDisplay(GuildService guildService) {
        this.guildService = guildService;
    }

    /** @return le nom du joueur ou de la guilde, « ? » s'il est inconnu */
    public String getOwnerName(ShopOwner owner) {
        return switch (owner) {
            case PlayerShopOwner(PlayerId ownerPlayer) -> Optional.ofNullable(Bukkit.getOfflinePlayer(ownerPlayer.value()).getName())
                    .orElse("?");
            case GuildShopOwner guildOwner -> Optional.ofNullable(guildService.getById(guildOwner.guildId().value()))
                    .map(Guild::getName)
                    .orElse("?");
        };
    }

    /** @return « Campement de … » ou « Guilde … », en or, avec le nom déjà lu par {@link #getOwnerName} */
    public Component formatOwnerTitle(ShopOwner owner, String ownerName) {
        return switch (owner) {
            case PlayerShopOwner _ -> Component.text("Campement de " + ownerName, NamedTextColor.GOLD);
            case GuildShopOwner _ -> Component.text("Guilde " + ownerName, NamedTextColor.GOLD);
        };
    }
}
