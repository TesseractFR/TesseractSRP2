package onl.tesseract.srp.market.adapter.userside.controller.message;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.item.ItemQuantity;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import onl.tesseract.srp.market.adapter.mapper.MaterialMapper;
import onl.tesseract.srp.market.domain.model.auction.AuctionListing;
import onl.tesseract.srp.market.domain.model.auction.AuctionPurchase;
import onl.tesseract.srp.market.domain.model.auction.ListingQuota;
import onl.tesseract.srp.market.domain.model.exception.*;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopLocation;
import onl.tesseract.srp.market.domain.model.shop.ShopTerms;
import onl.tesseract.srp.market.domain.model.shop.ShopTrade;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static onl.tesseract.srp.market.adapter.userside.controller.message.MarketChatFormats.AUCTION_CHAT_ERROR;
import static onl.tesseract.srp.market.adapter.userside.controller.message.MarketChatFormats.AUCTION_CHAT_FORMAT;
import static onl.tesseract.srp.market.adapter.userside.controller.message.MarketChatFormats.AUCTION_CHAT_SUCCESS;
import static onl.tesseract.srp.market.adapter.userside.controller.message.MarketChatFormats.SHOP_CHAT_ERROR;
import static onl.tesseract.srp.market.adapter.userside.controller.message.MarketChatFormats.SHOP_CHAT_FORMAT;
import static onl.tesseract.srp.market.adapter.userside.controller.message.MarketChatFormats.SHOP_CHAT_SUCCESS;

/** Formate les textes du marché affichés aux joueurs, dont la traduction des refus métier. */
@org.springframework.stereotype.Component
public class MarketMessageFormatter {
    /**
     * Couleurs de la pancarte d'un shop sur un bois clair : très sombres, pour garder du contraste même sur le bouleau,
     * le bambou ou le chêne pâle ; les libellés en gris presque noir, pas en brun qui se fondrait dans le bois.
     */
    private static final SignPalette LIGHT_WOOD = new SignPalette(TextColor.color(0x2B2B2B), TextColor.color(0x0B5D1E),
            TextColor.color(0x0A3D91), TextColor.color(0x7A1500), TextColor.color(0x9E0000), NamedTextColor.BLACK);
    /** Couleurs de la pancarte d'un shop sur un bois sombre : claires, pour rester lisibles. */
    private static final SignPalette DARK_WOOD = new SignPalette(TextColor.color(0xD9C9B0), TextColor.color(0x8BE09C),
            TextColor.color(0x9CC8FF), TextColor.color(0xFFD27A), TextColor.color(0xFF9090), NamedTextColor.WHITE);
    private static final String OWNER_CANNOT_AFFORD = "Le propriétaire du shop n'a plus les fonds pour racheter.";
    /** Relie l'objet échangé à son prix : « 16 Titane pour 200 lys ». */
    private static final Component FOR_SEPARATOR = Component.text(" pour ");

    /** Le nom d'un item vanilla est traduit par le client, dans la langue du joueur. */
    public Component formatItemName(MaterialName material) {
        return Component.translatable(MaterialMapper.toMaterial(material));
    }

    /**
     * @param darkWood {@code true} si la pancarte est d'un bois sombre : le texte s'écrit en clair
     * @return les quatre lignes de la pancarte : ce que fait le joueur ici entre crochets, l'item, le prix d'un item,
     * et le stock ou la place qui reste
     */
    public List<Component> formatSignLines(Shop shop, ItemQuantity available, boolean darkWood) {
        SignPalette palette = darkWood ? DARK_WOOD : LIGHT_WOOD;
        ShopTerms terms = shop.getTerms();
        Component action = Component.text("[ ", palette.frame())
                .append(terms.isSelling()
                        ? Component.text("Acheter", palette.buy(), TextDecoration.BOLD)
                        : Component.text("Vendre", palette.sell(), TextDecoration.BOLD))
                .append(Component.text(" ]", palette.frame()));
        Component price = Component.text(formatAmount(terms.unitPrice()), palette.price(), TextDecoration.BOLD)
                .append(Component.text(" / u", palette.frame()));
        Component availability;
        if (available.isZero()) {
            availability = Component.text(terms.isSelling() ? "Rupture" : "Complet", palette.empty(), TextDecoration.ITALIC);
        } else {
            availability = Component.text(terms.isSelling() ? "Stock : " : "Place : ", palette.frame())
                    .append(Component.text(available.value(), palette.text()));
        }
        return List.of(action, formatItemName(shop.getMaterial()).color(palette.text()), price, availability);
    }

    /** Couleurs du texte d'une pancarte de shop. */
    private record SignPalette(TextColor frame, TextColor buy, TextColor sell, TextColor price, TextColor empty, TextColor text) {
    }

    public Component formatShopCreated(Shop shop) {
        return SHOP_CHAT_SUCCESS.append(Component.text("Shop créé : ")).append(formatItemName(shop.getMaterial()))
                .append(Component.text(shop.getTerms().isSelling() ? ". Remplis le coffre pour vendre." : ". Garde des lys pour racheter."));
    }

    public Component formatShopUpdated(ShopTerms terms) {
        return SHOP_CHAT_SUCCESS.append(Component.text(terms.isSelling() ? "Ton shop vend à " : "Ton shop rachète à "))
                .append(formatPrice(terms.unitPrice())).append(Component.text(" l'unité."));
    }

    public Component formatShopDeleted() {
        return success("Shop supprimé : le coffre et son contenu restent en place.");
    }

    public Component formatPurchase(ShopTrade trade) {
        return formatTrade("Achat", trade, Component.text(formatAmount(trade.totalPrice()), NamedTextColor.GOLD));
    }

    public Component formatSale(ShopTrade trade) {
        return formatTrade("Vente", trade, Component.text("+" + formatAmount(trade.totalPrice()), NamedTextColor.GREEN));
    }

    /** @return « Achat : 16 × Titane pour 200 lys », le total dans la couleur de l'opération */
    private Component formatTrade(String operation, ShopTrade trade, Component totalPrice) {
        return SHOP_CHAT_FORMAT.append(Component.text(operation + " : " + trade.itemCount().value() + " × "))
                .append(formatItemName(trade.material())).append(FOR_SEPARATOR).append(totalPrice);
    }

    /** @return l'invitation à suivre le repère doré de la locator bar jusqu'au coffre du shop */
    public Component formatShopWaypointShown(ShopLocation location, Duration lifetime) {
        return SHOP_CHAT_FORMAT.append(Component.text("Suis la balise dorée de ta barre de repères jusqu'au coffre du shop ("
                + location.x() + ", " + location.y() + ", " + location.z() + "). Elle disparaît dans "
                + lifetime.toMinutes() + " minutes."));
    }

    public Component formatItemNotSimple() {
        return error("Seuls les items simples, sans enchantement, nom ni effet, se vendent en shop.");
    }

    public Component formatSignSpaceMissing() {
        return error("Laisse un côté libre à côté du conteneur : la pancarte du shop s'y pose.");
    }

    public Component formatInvalidNumber() {
        return error("Saisis un nombre entier positif ou nul.");
    }

    public Component formatShopBroken() {
        return success("Shop supprimé avec son coffre.");
    }

    public Component formatSignBreakDenied() {
        return error("C'est la pancarte d'un shop : casse le coffre pour supprimer le shop.");
    }

    public Component formatChestBreakDenied() {
        return error("C'est un shop : seul un gestionnaire de ce shop peut casser son coffre.");
    }

    public Component formatChestExtensionDenied() {
        return error("Seul un gestionnaire de ce shop peut agrandir son coffre.");
    }

    public Component formatPrice(MoneyValue price) {
        return Component.text(formatAmount(price), NamedTextColor.GOLD);
    }

    /** @return le montant suivi de l'unité, par exemple « 1200 lys » */
    public String formatAmount(MoneyValue amount) {
        return amount.value() + " lys";
    }

    /** @return les annonces du vendeur sur sa limite, « 3 / 5 », en rouge quand la limite est atteinte */
    public Component formatListingQuota(ListingQuota quota) {
        return Component.text(quota.activeListings() + " / " + quota.maxListings(),
                quota.isReached() ? NamedTextColor.RED : NamedTextColor.WHITE);
    }

    /** @return par exemple « 2 j 5 h », « 3 h 12 min » ou « 4 min », arrondi à la minute inférieure */
    public String formatRemainingTime(Instant expiresAt, Instant now) {
        Duration remaining = Duration.between(now, expiresAt);
        if (remaining.toDays() > 0) {
            return remaining.toDays() + " j " + remaining.toHoursPart() + " h";
        }
        if (remaining.toHours() > 0) {
            return remaining.toHours() + " h " + remaining.toMinutesPart() + " min";
        }
        return Math.max(0, remaining.toMinutes()) + " min";
    }

    public Component formatListingCreated(Component itemName, AuctionListing listing, MoneyValue deposit) {
        return AUCTION_CHAT_SUCCESS.append(Component.text("Mis en vente : ")).append(itemName)
                .append(FOR_SEPARATOR).append(formatPrice(listing.price()))
                .append(Component.text(". Dépôt payé : ")).append(formatPrice(deposit))
                .append(Component.text("."));
    }

    public Component formatAuctionPurchase(Component itemName, AuctionPurchase purchase) {
        Component message = AUCTION_CHAT_FORMAT.append(Component.text("Achat : ")).append(itemName)
                .append(FOR_SEPARATOR).append(formatPrice(purchase.listing().price())).append(Component.text("."));
        return purchase.deliveredToRetrievalBox()
                ? message.append(Component.text(" Ton inventaire est plein : l'objet t'attend dans ta boîte de retrait (/hdv).",
                NamedTextColor.YELLOW))
                : message;
    }

    public Component formatListingWithdrawn(Component itemName) {
        return AUCTION_CHAT_FORMAT.append(Component.text("Annonce retirée : ")).append(itemName)
                .append(Component.text(" t'attend dans ta boîte de retrait."));
    }

    public Component formatItemRetrieved(Component itemName) {
        return AUCTION_CHAT_SUCCESS.append(Component.text("Récupéré : ")).append(itemName).append(Component.text("."));
    }

    public Component formatItemsRetrieved(int retrievedCount, int remainingCount) {
        String text = retrievedCount + " objet(s) récupéré(s).";
        return remainingCount == 0
                ? AUCTION_CHAT_SUCCESS.append(Component.text(text))
                : AUCTION_CHAT_FORMAT.append(Component.text(text + " Ton inventaire est plein : " + remainingCount
                + " objet(s) restent dans la boîte.", NamedTextColor.YELLOW));
    }

    public Component formatRetrievalBoxNotice(int itemCount) {
        return AUCTION_CHAT_FORMAT.append(Component.text(itemCount + " objet(s) t'attendent dans ta boîte de retrait : ", NamedTextColor.YELLOW))
                .append(Component.text("/hdv", NamedTextColor.GOLD));
    }

    public Component formatNoCustomItemToSell() {
        return AUCTION_CHAT_ERROR.append(Component.text("Tu n'as aucun item custom ni parchemin de contrat à mettre en vente."));
    }

    public Component formatRefusal(MarketException refusal) {
        return error(describeRefusal(refusal));
    }

    /** Le même refus qu'en shop, sous le préfixe de l'hôtel des ventes. */
    public Component formatAuctionRefusal(MarketException refusal) {
        return AUCTION_CHAT_ERROR.append(Component.text(describeRefusal(refusal)));
    }

    private String describeRefusal(MarketException refusal) {
        return switch (refusal) {
            case CustomItemNotAllowedInShopException _ -> "Les items custom se vendent à l'hôtel des ventes, pas en shop.";
            case ShopInWildernessException _ -> "Un shop ne se crée pas dans la nature : pose-le dans ton campement ou sur le territoire de ta guilde.";
            case ShopInForeignCampementException _ -> "Ce campement n'est pas le tien : tu ne peux pas y créer de shop.";
            case GuildShopNotAllowedException _ -> "Tu ne gères pas les shops de cette guilde.";
            case ShopAlreadyExistsException _ -> "Ce coffre est déjà un shop.";
            case ShopLimitReachedException limit -> "Tu as déjà tes " + limit.getMaxShops() + " shops.";
            case ShopNotFoundException _ -> "Ce shop n'existe plus.";
            case ShopManagementNotAllowedException _ -> "Tu ne gères pas ce shop.";
            case ShopOfferNotAvailableException _ -> "Ce shop ne propose plus cette opération : son propriétaire l'a changé.";
            case OwnShopTradeException _ -> "Tu ne peux pas commercer avec un shop que tu gères.";
            case InvalidTradeQuantityException _ -> "Choisis au moins un item.";
            case NotEnoughShopStockException _ -> "Le shop n'a plus assez de stock.";
            case NotEnoughShopSpaceException _ -> "Le coffre du shop est plein.";
            case NotEnoughInventorySpaceException _ -> "Ton inventaire n'a pas assez de place.";
            case NotEnoughItemsToSellException _ -> "Tu n'as pas les items à vendre.";
            case NotEnoughPlayerMoneyException _ -> "Tu n'as pas assez de lys.";
            case NotEnoughGuildMoneyException _ -> OWNER_CANNOT_AFFORD;
            case ShopPriceChangedException changed -> "Le prix de ce shop vient de changer : il est maintenant de "
                    + formatAmount(changed.getCurrentUnitPrice()) + " l'unité. Rouvre le shop pour accepter ce prix.";
            case NotSellableAtAuctionException _ -> "Seuls les items custom et les parchemins de contrat se vendent à l'hôtel des ventes.";
            case InvalidListingPriceException _ -> "Une annonce se vend au moins 1 lys.";
            case InvalidLotQuantityException _ -> "Mets en vente au moins un item.";
            case NotEnoughItemsToListException _ -> "Tu n'as pas cette quantité dans ton inventaire.";
            case InvalidContractScrollException _ -> "Le contrat de ce parchemin a expiré : il ne vaut plus rien.";
            case ListingLimitReachedException limit -> "Tu as déjà tes " + limit.getMaxListings() + " annonces.";
            case ListingNotFoundException _ -> "Cette annonce n'existe plus.";
            case OwnListingPurchaseException _ -> "Tu ne peux pas acheter ta propre annonce.";
            case RetrievalItemNotFoundException _ -> "Cet objet n'est plus dans ta boîte de retrait.";
            case RetrievalItemNotOwnedException _ -> "Cet objet n'est pas dans ta boîte de retrait.";
            case ListingNotOwnedException _ -> "Cette annonce n'est pas la tienne.";
            case NotEnoughRetrievalSpaceException _ -> "Ton inventaire n'a pas assez de place.";
        };
    }

    /** Au rachat, c'est le propriétaire du shop qui paie : le manque d'argent n'est pas toujours celui du client. */
    public Component formatTradeRefusal(MarketException refusal, PlayerId client) {
        return refusal instanceof NotEnoughPlayerMoneyException notEnoughMoney && !notEnoughMoney.getPlayer().equals(client)
                ? error(OWNER_CANNOT_AFFORD)
                : formatRefusal(refusal);
    }

    private static Component success(String text) {
        return SHOP_CHAT_SUCCESS.append(Component.text(text));
    }

    private static Component error(String text) {
        return SHOP_CHAT_ERROR.append(Component.text(text));
    }
}
