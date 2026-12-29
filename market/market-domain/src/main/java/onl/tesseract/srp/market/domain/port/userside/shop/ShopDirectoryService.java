package onl.tesseract.srp.market.domain.port.userside.shop;

import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.domain.model.exception.ShopNotFoundException;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopId;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Donne accès aux shops : un shop précis, celui d'un coffre, et l'annuaire de tous les shops par item. */
public class ShopDirectoryService {
    private final ShopRepository shopRepository;

    public ShopDirectoryService(ShopRepository shopRepository) {
        this.shopRepository = shopRepository;
    }

    /**
     * @return le shop
     * @throws ShopNotFoundException s'il n'existe pas
     */
    public Shop getById(ShopId shopId) {
        return shopRepository.getById(shopId);
    }

    /** @return le shop de ce coffre, ou {@link Optional#empty()} si le coffre n'est pas un shop */
    public Optional<Shop> findShopByLocation(ShopLocation location) {
        return shopRepository.findByLocation(location);
    }

    /** @return les shops de ce joueur ou de cette guilde, liste vide s'il n'en a aucun */
    public List<Shop> findShopsByOwner(ShopOwner owner) {
        return shopRepository.findAll().stream().filter(shop -> shop.getOwner().equals(owner)).toList();
    }

    /** @return les shops regroupés par item vendu ou racheté, pour l'annuaire ; table vide s'il n'y en a aucun */
    public Map<MaterialName, List<Shop>> findShopsGroupByMaterial() {
        return shopRepository.findAll().stream()
                .collect(Collectors.groupingBy(Shop::getMaterial, LinkedHashMap::new, Collectors.toList()));
    }
}
