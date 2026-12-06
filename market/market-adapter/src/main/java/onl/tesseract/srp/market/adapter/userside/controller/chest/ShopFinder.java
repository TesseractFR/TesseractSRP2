package onl.tesseract.srp.market.adapter.userside.controller.chest;

import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import org.bukkit.block.Block;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Retrouve le shop d'un bloc du monde : son conteneur ou une moitié de son double coffre. */
@Component
public class ShopFinder {
    private final ShopDirectoryService shopDirectoryService;

    public ShopFinder(ShopDirectoryService shopDirectoryService) {
        this.shopDirectoryService = shopDirectoryService;
    }

    /** @return le shop de ce conteneur, ou de l'autre moitié du double coffre, ou {@link Optional#empty()} s'il n'en a pas */
    public Optional<Shop> findShopOfContainer(Block container) {
        return ShopContainers.findShopContainer(container).flatMap(this::findShopByLocation);
    }

    private Optional<Shop> findShopByLocation(Block shopContainer) {
        return shopDirectoryService.findShopByLocation(ShopContainers.toShopLocation(shopContainer));
    }
}
