package onl.tesseract.srp.market.domain.model.exception;

/**
 * Racine des refus métier du module marché. La hiérarchie est scellée pour que les adapters
 * qui traduisent ces exceptions en message soient forcés par le compilateur de traiter chaque cas.
 */
public abstract sealed class MarketException extends RuntimeException
        permits CustomItemNotAllowedInShopException,
        ShopInWildernessException,
        ShopInForeignCampementException,
        GuildShopNotAllowedException,
        ShopAlreadyExistsException,
        ShopLimitReachedException,
        ShopNotFoundException,
        ShopManagementNotAllowedException,
        ShopOfferNotAvailableException,
        OwnShopTradeException,
        InvalidTradeQuantityException,
        NotEnoughShopStockException,
        NotEnoughShopSpaceException,
        NotEnoughInventorySpaceException,
        NotEnoughItemsToSellException,
        NotEnoughPlayerMoneyException,
        NotEnoughGuildMoneyException,
        ShopPriceChangedException,
        NotSellableAtAuctionException,
        InvalidListingPriceException,
        InvalidLotQuantityException,
        NotEnoughItemsToListException,
        InvalidContractScrollException,
        ScrollPriceAboveCapException,
        ListingLimitReachedException,
        ListingNotFoundException,
        ListingNotOwnedException,
        OwnListingPurchaseException,
        RetrievalItemNotFoundException,
        RetrievalItemNotOwnedException,
        NotEnoughRetrievalSpaceException {

    protected MarketException(String message) {
        super(message);
    }
}
