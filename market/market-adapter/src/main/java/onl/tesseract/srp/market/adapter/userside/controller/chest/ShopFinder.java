package onl.tesseract.srp.market.adapter.userside.controller.chest;

import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import org.bukkit.block.Block;
import org.bukkit.inventory.InventoryHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Retrouve le shop d'un bloc du monde : son conteneur, une moitié de son double coffre ou sa pancarte. */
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

    /** @return le shop de cet inventaire, ou {@link Optional#empty()} s'il n'est pas celui d'un conteneur de shop */
    public Optional<Shop> findShopOfContainer(InventoryHolder holder) {
        return ShopContainers.findShopContainer(holder).flatMap(this::findShopByLocation);
    }

    /** @return le shop de cette pancarte, celui du conteneur voisin qu'elle désigne, ou {@link Optional#empty()} */
    public Optional<Shop> findShopOfSign(Block sign) {
        return ShopContainers.findSignShopId(sign).flatMap(shopId -> ShopContainers.SIDES.stream()
                .map(sign::getRelative)
                .map(this::findShopOfContainer)
                .flatMap(Optional::stream)
                .filter(shop -> shop.getId().equals(shopId))
                .findFirst());
    }

    private Optional<Shop> findShopByLocation(Block shopContainer) {
        return shopDirectoryService.findShopByLocation(ShopContainers.toShopLocation(shopContainer));
    }
}
