package onl.tesseract.srp.market.domain.model.shop;

/** Propriétaire d'un shop : un joueur au campement, une guilde sur son territoire. */
public sealed interface ShopOwner permits PlayerShopOwner, GuildShopOwner {
}
