package onl.tesseract.srp.market.domain.port.userside.shop;

import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.market.domain.model.exception.InvalidTradeQuantityException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughGuildMoneyException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughInventorySpaceException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughItemsToSellException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughPlayerMoneyException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughShopSpaceException;
import onl.tesseract.srp.market.domain.model.exception.NotEnoughShopStockException;
import onl.tesseract.srp.market.domain.model.exception.OwnShopTradeException;
import onl.tesseract.srp.market.domain.model.exception.ShopNotFoundException;
import onl.tesseract.srp.market.domain.model.exception.ShopOfferNotAvailableException;
import onl.tesseract.srp.market.domain.model.exception.ShopPriceChangedException;
import onl.tesseract.srp.market.domain.model.shop.GuildId;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopId;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.market.domain.model.shop.ShopTrade;
import onl.tesseract.srp.market.domain.model.shop.ShopTradeCapacity;
import onl.tesseract.srp.market.domain.port.serverside.PlayerInventoryPort;
import onl.tesseract.srp.market.domain.port.serverside.PlayerMoneyPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.GuildBankPort;
import onl.tesseract.srp.market.domain.port.serverside.shop.ShopStockPort;

/**
 * Fait acheter et vendre les joueurs aux shops. L'argent va au propriétaire, ou lui est pris au moment du
 * rachat : rien n'est réservé d'avance. Le paiement, le coffre et l'inventaire ne sont pas dans une même
 * transaction ; tout s'exécute sur le thread principal, donc rien ne change entre les vérifications et les mouvements.
 */
public class ShopTradeService {
    private final ShopStockPort shopStockPort;
    private final PlayerInventoryPort playerInventoryPort;
    private final PlayerMoneyPort playerMoneyPort;
    private final GuildBankPort guildBankPort;
    private final ShopDirectoryService shopDirectoryService;
    private final ShopAccessService shopAccessService;

    public ShopTradeService(ShopStockPort shopStockPort, PlayerInventoryPort playerInventoryPort, PlayerMoneyPort playerMoneyPort,
                            GuildBankPort guildBankPort, ShopDirectoryService shopDirectoryService,
                            ShopAccessService shopAccessService) {
        this.shopStockPort = shopStockPort;
        this.playerInventoryPort = playerInventoryPort;
        this.playerMoneyPort = playerMoneyPort;
        this.guildBankPort = guildBankPort;
        this.shopDirectoryService = shopDirectoryService;
        this.shopAccessService = shopAccessService;
    }

    /**
     * @return ce que le joueur peut échanger avec le shop : son stock et la place du joueur s'il vend, sa place libre et
     * ce que le joueur possède s'il rachète
     * @throws ShopNotFoundException si le shop n'existe plus
     */
    public ShopTradeCapacity getTradeCapacity(PlayerId player, ShopId shopId) {
        Shop shop = shopDirectoryService.getById(shopId);
        ItemQuantity playerQuantity = switch (shop.getTerms().mode()) {
            case SELLING -> playerInventoryPort.getFreeSpace(player, shop.getMaterial());
            case BUYING -> playerInventoryPort.countItems(player, shop.getMaterial());
        };
        return new ShopTradeCapacity(countAvailable(shop), playerQuantity);
    }

    /**
     * @return ce que le shop peut encore échanger, affiché sur sa pancarte : son stock s'il vend, la place libre de son
     * coffre s'il rachète
     * @throws ShopNotFoundException si le shop n'existe plus
     */
    public ItemQuantity getAvailableQuantity(ShopId shopId) {
        return countAvailable(shopDirectoryService.getById(shopId));
    }

    private ItemQuantity countAvailable(Shop shop) {
        return switch (shop.getTerms().mode()) {
            case SELLING -> shopStockPort.countItems(shop.getLocation(), shop.getMaterial());
            case BUYING -> shopStockPort.getFreeSpace(shop.getLocation(), shop.getMaterial());
        };
    }

    /**
     * Le joueur achète des items au shop, au prix qu'il a vu en ouvrant l'échange.
     *
     * @param expectedUnitPrice prix d'un item affiché au joueur : si le propriétaire l'a changé depuis, rien n'est échangé
     * @return la transaction effectuée
     * @throws ShopNotFoundException si le shop n'existe plus
     * @throws ShopOfferNotAvailableException si le shop ne vend pas
     * @throws ShopPriceChangedException si le prix n'est plus celui affiché au joueur
     * @throws OwnShopTradeException si le joueur gère le shop
     * @throws InvalidTradeQuantityException si la quantité est nulle
     * @throws NotEnoughShopStockException si le coffre n'a pas assez d'items
     * @throws NotEnoughInventorySpaceException si l'inventaire du joueur n'a pas la place
     * @throws NotEnoughPlayerMoneyException si le joueur ne peut pas payer
     */
    public ShopTrade buy(PlayerId player, ShopId shopId, MoneyValue expectedUnitPrice, ItemQuantity quantity) {
        Shop shop = getTradableShop(player, shopId);
        if (!shop.getTerms().isSelling()) {
            throw new ShopOfferNotAvailableException(shopId);
        }
        requireUnitPrice(shop, expectedUnitPrice);
        ShopTrade trade = new ShopTrade(shopId, shop.getMaterial(), quantity, shop.priceFor(quantity));
        if (shopStockPort.countItems(shop.getLocation(), shop.getMaterial()).isLessThan(quantity)) {
            throw new NotEnoughShopStockException(shopId, quantity);
        }
        if (playerInventoryPort.getFreeSpace(player, shop.getMaterial()).isLessThan(quantity)) {
            throw new NotEnoughInventorySpaceException(player, quantity);
        }
        playerMoneyPort.withdraw(player, trade.totalPrice());
        shopStockPort.removeItems(shop.getLocation(), shop.getMaterial(), quantity);
        playerInventoryPort.giveItems(player, shop.getMaterial(), quantity);
        depositToOwner(shop.getOwner(), trade.totalPrice());
        return trade;
    }

    /**
     * Le joueur vend des items au shop, qui les rachète avec l'argent de son propriétaire, au prix que le joueur a vu
     * en ouvrant l'échange.
     *
     * @param expectedUnitPrice prix d'un item affiché au joueur : si le propriétaire l'a changé depuis, rien n'est échangé
     * @return la transaction effectuée
     * @throws ShopNotFoundException si le shop n'existe plus
     * @throws ShopOfferNotAvailableException si le shop ne rachète pas
     * @throws ShopPriceChangedException si le prix n'est plus celui affiché au joueur
     * @throws OwnShopTradeException si le joueur gère le shop
     * @throws InvalidTradeQuantityException si la quantité est nulle
     * @throws NotEnoughItemsToSellException si le joueur n'a pas les items
     * @throws NotEnoughShopSpaceException si le coffre n'a pas la place
     * @throws NotEnoughPlayerMoneyException si le joueur propriétaire ne peut pas payer
     * @throws NotEnoughGuildMoneyException si la guilde propriétaire ne peut pas payer
     */
    public ShopTrade sell(PlayerId player, ShopId shopId, MoneyValue expectedUnitPrice, ItemQuantity quantity) {
        Shop shop = getTradableShop(player, shopId);
        if (!shop.getTerms().isBuying()) {
            throw new ShopOfferNotAvailableException(shopId);
        }
        requireUnitPrice(shop, expectedUnitPrice);
        ShopTrade trade = new ShopTrade(shopId, shop.getMaterial(), quantity, shop.priceFor(quantity));
        if (playerInventoryPort.countItems(player, shop.getMaterial()).isLessThan(quantity)) {
            throw new NotEnoughItemsToSellException(player, quantity);
        }
        if (shopStockPort.getFreeSpace(shop.getLocation(), shop.getMaterial()).isLessThan(quantity)) {
            throw new NotEnoughShopSpaceException(shopId, quantity);
        }
        withdrawFromOwner(shop.getOwner(), trade.totalPrice());
        playerInventoryPort.removeItems(player, shop.getMaterial(), quantity);
        shopStockPort.addItems(shop.getLocation(), shop.getMaterial(), quantity);
        playerMoneyPort.deposit(player, trade.totalPrice());
        return trade;
    }

    private Shop getTradableShop(PlayerId player, ShopId shopId) {
        Shop shop = shopDirectoryService.getById(shopId);
        if (shopAccessService.canManage(player, shop)) {
            throw new OwnShopTradeException(player, shopId);
        }
        return shop;
    }

    /** Le propriétaire peut changer son prix pendant qu'un joueur a l'échange ouvert : le joueur ne paie que le prix qu'il a vu. */
    private static void requireUnitPrice(Shop shop, MoneyValue expectedUnitPrice) {
        MoneyValue currentUnitPrice = shop.getTerms().unitPrice();
        if (currentUnitPrice.value().compareTo(expectedUnitPrice.value()) != 0) {
            throw new ShopPriceChangedException(shop.getId(), expectedUnitPrice, currentUnitPrice);
        }
    }

    private void depositToOwner(ShopOwner owner, MoneyValue amount) {
        switch (owner) {
            case PlayerShopOwner(PlayerId ownerPlayer) -> playerMoneyPort.deposit(ownerPlayer, amount);
            case GuildShopOwner(GuildId ownerGuildId) -> guildBankPort.deposit(ownerGuildId, amount);
        }
    }

    private void withdrawFromOwner(ShopOwner owner, MoneyValue amount) {
        switch (owner) {
            case PlayerShopOwner(PlayerId ownerPlayer) -> playerMoneyPort.withdraw(ownerPlayer, amount);
            case GuildShopOwner(GuildId ownerGuildId) -> guildBankPort.withdraw(ownerGuildId, amount);
        }
    }
}
