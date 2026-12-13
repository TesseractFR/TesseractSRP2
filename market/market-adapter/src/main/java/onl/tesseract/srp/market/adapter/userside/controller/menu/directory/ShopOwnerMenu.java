package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.srp.market.adapter.mapper.MaterialMapper;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuPages;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Comparator;
import java.util.List;

import static net.kyori.adventure.text.Component.text;

/**
 * Shops d'un propriétaire : vingt ventes au plus à gauche, vingt rachats au plus à droite, séparés par une colonne
 * sombre. Les limites de shops par grade et par rang de guilde restent bien en dessous.
 */
public class ShopOwnerMenu extends Menu {
    private static final int OFFER_COLUMNS = 4;
    private static final int OFFER_ROWS = 5;
    private static final int SEPARATOR_COLUMN = 4;
    private static final int BUYBACK_FIRST_COLUMN = 5;
    private static final int ROW_SIZE = 9;
    private static final int BACK_SLOT = MarketMenuPages.buttonSlot(0);
    private static final int INFORMATION_SLOT = MarketMenuPages.buttonSlot(2);
    private static final int TELEPORT_SLOT = MarketMenuPages.buttonSlot(4);

    private final ShopOwner owner;
    private final List<Shop> shops;
    private final ShopOwnerTeleporter shopOwnerTeleporter;
    private final MarketMessageFormatter marketMessageFormatter;

    /**
     * @param ownerName nom du joueur ou de la guilde, déjà lu par l'annuaire
     * @param previous  l'annuaire, rouvert par le bouton de retour
     */
    public ShopOwnerMenu(ShopOwner owner, String ownerName, List<Shop> shops, ShopOwnerTeleporter shopOwnerTeleporter,
                         MarketMessageFormatter marketMessageFormatter, Menu previous) {
        super(MenuSize.Six, ShopOwnerDisplay.formatOwnerTitle(owner, ownerName), previous);
        this.owner = owner;
        this.shops = shops;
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
            addButton(MarketMenuPages.buttonSlot(column), background);
        }
        List<Shop> sortedShops = shops.stream()
                .filter(shop -> MaterialMapper.findMaterial(shop.getMaterial()).isPresent())
                .sorted(Comparator.comparing(shop -> shop.getMaterial().value()))
                .toList();
        placeOffers(sortedShops.stream().filter(shop -> shop.getTerms().isSelling()).toList(), 0, true);
        placeOffers(sortedShops.stream().filter(shop -> shop.getTerms().isBuying()).toList(), BUYBACK_FIRST_COLUMN, false);

        addButton(BACK_SLOT, MarketMenuIcons.createBackIcon(), () -> previous.open(viewer));
        addButton(INFORMATION_SLOT, MarketMenuIcons.createInformationIcon(new ItemLoreBuilder()
                .bullet().append(text("À gauche, ce que le lieu vend", NamedTextColor.GRAY)).newline()
                .bullet().append(text("À droite, ce qu'il rachète", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Les prix sont à l'unité", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Commerce sur place, au coffre du shop", NamedTextColor.GRAY)).newline()
                .get()));
        addButton(TELEPORT_SLOT, MarketMenuIcons.createIcon(new ItemStack(Material.ENDER_PEARL), Component.text("Se téléporter", NamedTextColor.GOLD),
                        new ItemLoreBuilder()
                                .append(text(owner instanceof PlayerShopOwner ? "Au spawn du campement" : "Au spawn de la guilde",
                                        NamedTextColor.GRAY))
                                .newline(2)
                                .action().append(text("Clique pour t'y rendre", NamedTextColor.YELLOW)).newline()
                                .get()),
                () -> shopOwnerTeleporter.teleport(viewer, owner));
    }

    private void placeOffers(List<Shop> offers, int firstColumn, boolean sale) {
        for (int index = 0; index < Math.min(offers.size(), OFFER_COLUMNS * OFFER_ROWS); index++) {
            addButton(index / OFFER_COLUMNS * ROW_SIZE + firstColumn + index % OFFER_COLUMNS, createOfferIcon(offers.get(index), sale));
        }
    }

    private ItemStack createOfferIcon(Shop shop, boolean sale) {
        ItemStack base = new ItemStack(MaterialMapper.toMaterial(shop.getMaterial()));
        Component price = marketMessageFormatter.formatPrice(shop.getTerms().unitPrice())
                .append(Component.text(" l'unité", NamedTextColor.GRAY));
        return MarketMenuIcons.createIcon(base, marketMessageFormatter.formatItemName(shop.getMaterial()).color(NamedTextColor.GOLD),
                new ItemLoreBuilder()
                        .addField(text(sale ? "Vente" : "Rachat"), price)
                        .addField(text("Coffre"), text(shop.getLocation().x() + ", " + shop.getLocation().y() + ", "
                                + shop.getLocation().z(), NamedTextColor.WHITE))
                        .get());
    }
}
