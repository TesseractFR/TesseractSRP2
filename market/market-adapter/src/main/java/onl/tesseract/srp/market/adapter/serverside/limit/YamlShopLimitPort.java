package onl.tesseract.srp.market.adapter.serverside.limit;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.serverside.yaml.MarketLimitConfig;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopLimitPort;
import onl.tesseract.srp.player.domain.port.userside.SrpPlayerProfileService;
import org.springframework.stereotype.Component;

/** Donne le nombre de shops autorisés selon leur propriétaire, lu dans {@code market.yml}. */
@Component
public class YamlShopLimitPort implements ShopLimitPort {
    /**
     * Aucun shop de guilde tant que la banque de guilde ne peut pas être créditée et débitée sans joueur :
     * l'argent des ventes n'aurait nulle part où aller.
     */
    // TODO renvoyer marketLimitConfig.getMaxShops(rang de la guilde) une fois GuildServiceBankPort relié.
    private static final int NO_GUILD_SHOP = 0;

    private final SrpPlayerProfileService srpPlayerProfileService;
    private final MarketLimitConfig marketLimitConfig;

    public YamlShopLimitPort(SrpPlayerProfileService srpPlayerProfileService, MarketLimitConfig marketLimitConfig) {
        this.srpPlayerProfileService = srpPlayerProfileService;
        this.marketLimitConfig = marketLimitConfig;
    }

    @Override
    public int getShopLimit(ShopOwner owner) {
        return switch (owner) {
            case PlayerShopOwner(PlayerId player) -> marketLimitConfig.getMaxShops(srpPlayerProfileService.getPlayer(player).getRank());
            case GuildShopOwner _ -> NO_GUILD_SHOP;
        };
    }
}
