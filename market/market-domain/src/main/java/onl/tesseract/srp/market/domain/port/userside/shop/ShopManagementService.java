package onl.tesseract.srp.market.domain.port.userside.shop;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.market.domain.model.exception.ShopManagementNotAllowedException;
import onl.tesseract.srp.market.domain.model.exception.ShopNotFoundException;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopId;
import onl.tesseract.srp.market.domain.model.shop.ShopTerms;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopRepository;

/** Modifie et supprime les shops de campement et de guilde, pour ceux qui les gèrent. */
public class ShopManagementService {
    private final ShopRepository shopRepository;
    private final ShopDirectoryService shopDirectoryService;
    private final ShopAccessService shopAccessService;

    public ShopManagementService(ShopRepository shopRepository, ShopDirectoryService shopDirectoryService,
                                 ShopAccessService shopAccessService) {
        this.shopRepository = shopRepository;
        this.shopDirectoryService = shopDirectoryService;
        this.shopAccessService = shopAccessService;
    }

    /**
     * Remplace le mode et le prix du shop.
     *
     * @throws ShopNotFoundException si le shop n'existe pas
     * @throws ShopManagementNotAllowedException si le joueur ne gère pas le shop
     */
    public void changeTerms(PlayerId player, ShopId shopId, ShopTerms terms) {
        Shop shop = shopDirectoryService.getById(shopId);
        requireCanManage(player, shop);
        shop.changeTerms(terms);
        shopRepository.save(shop);
    }

    /**
     * Supprime le shop. Le coffre et son contenu restent en place.
     *
     * @throws ShopNotFoundException si le shop n'existe pas
     * @throws ShopManagementNotAllowedException si le joueur ne gère pas le shop
     */
    public void deleteShop(PlayerId player, ShopId shopId) {
        requireCanManage(player, shopDirectoryService.getById(shopId));
        shopRepository.deleteById(shopId);
    }

    private void requireCanManage(PlayerId player, Shop shop) {
        if (!shopAccessService.canManage(player, shop)) {
            throw new ShopManagementNotAllowedException(player, shop.getId());
        }
    }
}
