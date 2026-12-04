package onl.tesseract.srp.market.domain.model.shop;

import lombok.NonNull;

/** Shop de guilde : il appartient à une guilde, et l'argent va dans sa banque. */
public record GuildShopOwner(@NonNull GuildId guildId) implements ShopOwner {
}
