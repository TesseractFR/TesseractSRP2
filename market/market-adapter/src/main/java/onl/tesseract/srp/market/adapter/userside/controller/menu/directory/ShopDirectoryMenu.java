package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenu;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenuEntry;
import onl.tesseract.srp.market.adapter.mapper.MaterialMapper;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Comparator;
import java.util.List;

import static net.kyori.adventure.text.Component.text;

/**
 * Annuaire des shops : les items vendus ou rachetés en shop, les plus échangés d'abord. Un clic ouvre les shops de
 * l'item ({@link ItemShopsMenu}).
 */
public class ShopDirectoryMenu extends PagedMenu {
    private static final String BACKGROUND_ID = "tesseract:shop_directory_menu";
    private static final int INFORMATION_COLUMN = 4;
    private static final int CLOSE_COLUMN = 7;

    private final ShopDirectoryService shopDirectoryService;
    private final ShopOwnerDisplay shopOwnerDisplay;
    private final ShopOwnerTeleporter shopOwnerTeleporter;
    private final MarketMessageFormatter marketMessageFormatter;

    public ShopDirectoryMenu(ShopDirectoryService shopDirectoryService, ShopOwnerDisplay shopOwnerDisplay,
                             ShopOwnerTeleporter shopOwnerTeleporter, MarketMessageFormatter marketMessageFormatter) {
        super(ShopMenuTitle.create(BACKGROUND_ID), null);
        this.shopDirectoryService = shopDirectoryService;
        this.shopOwnerDisplay = shopOwnerDisplay;
        this.shopOwnerTeleporter = shopOwnerTeleporter;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    @Override
    protected List<PagedMenuEntry> createEntries(Player viewer) {
        return shopDirectoryService.findShopsGroupByMaterial().entrySet().stream()
                .flatMap(entry -> MaterialMapper.findMaterial(entry.getKey())
                        .map(material -> new ItemShops(material, entry.getValue())).stream())
                .sorted(Comparator.comparingInt((ItemShops item) -> item.shops().size()).reversed()
                        .thenComparing(item -> item.material().name()))
                .map(item -> createItemEntry(viewer, item))
                .toList();
    }

    @Override
    protected void placeButtonRow(Player viewer) {
        addButton(buttonSlot(INFORMATION_COLUMN), MarketMenuIcons.createInformationIcon(new ItemLoreBuilder()
                .bullet().append(text("Les items vendus ou rachetés en shop", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Les plus échangés en premier", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Ouvre un item pour voir ses shops", NamedTextColor.GRAY)).newline()
                .newline()
                .addField(text("Items"), text(getEntryCount(), NamedTextColor.WHITE))
                .get()));
        addButton(buttonSlot(CLOSE_COLUMN), MarketMenuIcons.createCloseIcon(), this::close);
    }

    private PagedMenuEntry createItemEntry(Player viewer, ItemShops item) {
        long saleCount = item.shops().stream().filter(shop -> shop.getTerms().isSelling()).count();
        long buybackCount = item.shops().stream().filter(shop -> shop.getTerms().isBuying()).count();
        ItemLoreBuilder lore = new ItemLoreBuilder();
        if (saleCount > 0) {
            lore.bullet().append(formatShopCount("Vendu par ", saleCount, NamedTextColor.GREEN)).newline();
        }
        if (buybackCount > 0) {
            lore.bullet().append(formatShopCount("Racheté par ", buybackCount, NamedTextColor.AQUA)).newline();
        }
        lore.newline().action().append(text("Clique pour voir les shops", NamedTextColor.YELLOW)).newline();
        ItemStack icon = MarketMenuIcons.createIcon(new ItemStack(item.material()),
                Component.translatable(item.material(), NamedTextColor.GOLD), lore.get());
        return new PagedMenuEntry(icon, () -> new ItemShopsMenu(item.material(), item.shops(), shopOwnerDisplay,
                shopOwnerTeleporter, marketMessageFormatter, this).open(viewer));
    }

    /** @return « Vendu par 3 shops », le nombre dans sa couleur */
    private static Component formatShopCount(String label, long count, NamedTextColor countColor) {
        return text(label, NamedTextColor.GRAY)
                .append(text(count, countColor))
                .append(text(count > 1 ? " shops" : " shop", NamedTextColor.GRAY));
    }

    /** Un item de l'annuaire, son matériau Bukkit et ses shops. */
    private record ItemShops(Material material, List<Shop> shops) {
    }
}
