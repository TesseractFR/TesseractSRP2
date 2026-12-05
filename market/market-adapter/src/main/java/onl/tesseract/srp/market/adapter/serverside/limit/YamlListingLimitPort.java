package onl.tesseract.srp.market.adapter.serverside.limit;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.adapter.serverside.yaml.MarketLimitConfig;
import onl.tesseract.srp.market.domain.port.serverside.auction.ListingLimitPort;
import onl.tesseract.srp.player.domain.port.userside.SrpPlayerProfileService;
import org.springframework.stereotype.Component;

/** Donne le nombre d'annonces autorisées selon le grade du joueur, lu dans {@code market.yml}. */
@Component
public class YamlListingLimitPort implements ListingLimitPort {

    private final SrpPlayerProfileService srpPlayerProfileService;
    private final MarketLimitConfig marketLimitConfig;

    public YamlListingLimitPort(SrpPlayerProfileService srpPlayerProfileService, MarketLimitConfig marketLimitConfig) {
        this.srpPlayerProfileService = srpPlayerProfileService;
        this.marketLimitConfig = marketLimitConfig;
    }

    @Override
    public int getListingLimit(PlayerId player) {
        return marketLimitConfig.getMaxListings(srpPlayerProfileService.getPlayer(player).getRank());
    }
}
