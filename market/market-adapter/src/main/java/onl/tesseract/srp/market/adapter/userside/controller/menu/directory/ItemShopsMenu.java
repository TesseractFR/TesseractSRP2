package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.kyori.adventure.text.Component.text;

/**
 * Shops d'un item : à gauche ceux qui le vendent, du moins cher au plus cher, à droite ceux qui le rachètent, du mieux
 * payé au moins bien payé, séparés par une colonne sombre. Vingt offres au plus de chaque côté : les meilleures. Un clic
 * téléporte au spawn du lieu du shop.
 */
public class ItemShopsMenu extends Menu {
    private static final int OFFER_COLUMNS = 4;
    private static final int OFFER_ROWS = 5;
    private static final int SEPARATOR_COLUMN = 4;
    private static final int BUYBACK_FIRST_COLUMN = 5;
    private static final int ROW_SIZE = 9;
    private static final int BUTTON_ROW_START = OFFER_ROWS * ROW_SIZE;
    private static final int BACK_SLOT = BUTTON_ROW_START;
    private static final int INFORMATION_SLOT = BUTTON_ROW_START + 4;

    private final Material material;
    private final List<Shop> shops;
    private final ShopOwnerDisplay shopOwnerDisplay;
    private final ShopOwnerTeleporter shopOwnerTeleporter;
    private final MarketMessageFormatter marketMessageFormatter;

    /** @param previous l'annuaire, rouvert par le bouton de retour */
    public ItemShopsMenu(Material material, List<Shop> shops, ShopOwnerDisplay shopOwnerDisplay,
                         ShopOwnerTeleporter shopOwnerTeleporter, MarketMessageFormatter marketMessageFormatter, Menu previous) {
        super(MenuSize.Six, Component.translatable(material), previous);
        this.material = material;
        this.shops = shops;
        this.shopOwnerDisplay = shopOwnerDisplay;
        this.shopOwnerTeleporter = shopOwnerTeleporter;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    @Override
    public void placeButtons(Player viewer) {
        ItemStack separator = MarketMenuIcons.createIcon(new ItemStack(Material.BLACK_STAINED_GLASS_PANE), Component.empty(), List.of());
        ItemStack background = MarketMenuIcons.createIcon(new ItemStack(Material.GRAY_STAINED_GLASS_PANE), Component.empty(), List.of());
        for (int row = 0; row < OFFER_ROWS; row++) {
            addButton(row * ROW_SIZE + SEPARATOR_COLUMN, separator);
        }
        for (int column = 0; column < ROW_SIZE; column++) {
            addButton(BUTTON_ROW_START + column, background);
        }
        Map<ShopOwner, String> ownerNames = new HashMap<>();
        Comparator<Shop> byPrice = Comparator.comparing(shop -> shop.getTerms().unitPrice().value());
        placeOffers(viewer, shops.stream().filter(shop -> shop.getTerms().isSelling()).sorted(byPrice).toList(), 0, true, ownerNames);
        placeOffers(viewer, shops.stream().filter(shop -> shop.getTerms().isBuying()).sorted(byPrice.reversed()).toList(),
                BUYBACK_FIRST_COLUMN, false, ownerNames);

        addButton(BACK_SLOT, MarketMenuIcons.createBackIcon(), () -> previous.open(viewer));
        addButton(INFORMATION_SLOT, MarketMenuIcons.createInformationIcon(new ItemLoreBuilder()
                .bullet().append(text("À gauche, les shops qui le vendent", NamedTextColor.GRAY)).newline()
                .bullet().append(text("À droite, ceux qui le rachètent", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Les meilleurs prix en premier", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Commerce sur place, au coffre du shop", NamedTextColor.GRAY)).newline()
                .get()));
    }

    private void placeOffers(Player viewer, List<Shop> offers, int firstColumn, boolean sale, Map<ShopOwner, String> ownerNames) {
        for (int index = 0; index < Math.min(offers.size(), OFFER_COLUMNS * OFFER_ROWS); index++) {
            Shop shop = offers.get(index);
            String ownerName = ownerNames.computeIfAbsent(shop.getOwner(), shopOwnerDisplay::getOwnerName);
            addButton(index / OFFER_COLUMNS * ROW_SIZE + firstColumn + index % OFFER_COLUMNS, createOfferIcon(shop, ownerName, sale),
                    () -> shopOwnerTeleporter.teleport(viewer, shop.getOwner()));
        }
    }

    private ItemStack createOfferIcon(Shop shop, String ownerName, boolean sale) {
        Component price = marketMessageFormatter.formatPrice(shop.getTerms().unitPrice())
                .append(Component.text(" l'unité", NamedTextColor.GRAY));
        return MarketMenuIcons.createIcon(new ItemStack(material), shopOwnerDisplay.formatOwnerTitle(shop.getOwner(), ownerName),
                new ItemLoreBuilder()
                        .addField(text(sale ? "Vente" : "Rachat"), price)
                        .addField(text("Coffre"), text(shop.getLocation().x() + ", " + shop.getLocation().y() + ", "
                                + shop.getLocation().z(), NamedTextColor.WHITE))
                        .newline()
                        .action().append(text("Clique pour te téléporter au lieu", NamedTextColor.YELLOW)).newline()
                        .get());
    }
}
