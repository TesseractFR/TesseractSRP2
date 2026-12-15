package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenu;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenuEntry;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.kyori.adventure.text.Component.text;

/**
 * Annuaire des shops : les guildes puis les campements qui ont des shops. Un clic ouvre les shops du lieu.
 */
public class ShopDirectoryMenu extends PagedMenu {
    private static final int INFORMATION_COLUMN = 4;

    private final ShopDirectoryService shopDirectoryService;
    private final ShopOwnerDisplay shopOwnerDisplay;
    private final ShopOwnerTeleporter shopOwnerTeleporter;
    private final MarketMessageFormatter marketMessageFormatter;

    public ShopDirectoryMenu(ShopDirectoryService shopDirectoryService, ShopOwnerDisplay shopOwnerDisplay,
                             ShopOwnerTeleporter shopOwnerTeleporter, MarketMessageFormatter marketMessageFormatter) {
        super(Component.text("Annuaire des shops"), null);
        this.shopDirectoryService = shopDirectoryService;
        this.shopOwnerDisplay = shopOwnerDisplay;
        this.shopOwnerTeleporter = shopOwnerTeleporter;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    @Override
    protected List<PagedMenuEntry> createEntries(Player viewer) {
        Map<ShopOwner, List<Shop>> shopsByOwner = shopDirectoryService.findShopsGroupByOwner();
        Map<ShopOwner, String> ownerNames = new HashMap<>();
        shopsByOwner.keySet().forEach(owner -> ownerNames.put(owner, shopOwnerDisplay.getOwnerName(owner)));
        return shopsByOwner.entrySet().stream()
                .sorted(Comparator.comparing((Map.Entry<ShopOwner, List<Shop>> entry) -> entry.getKey() instanceof PlayerShopOwner)
                        .thenComparing(entry -> ownerNames.get(entry.getKey())))
                .map(entry -> createOwnerEntry(viewer, entry.getKey(), ownerNames.get(entry.getKey()), entry.getValue()))
                .toList();
    }

    @Override
    protected void placeButtonRow(Player viewer) {
        addButton(buttonSlot(INFORMATION_COLUMN), MarketMenuIcons.createInformationIcon(new ItemLoreBuilder()
                .bullet().append(text("Les campements et les guildes qui ont des shops", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Ouvre un lieu pour voir ses ventes et ses rachats", NamedTextColor.GRAY)).newline()
                .bullet().append(text("puis rends-toi sur place pour commercer", NamedTextColor.GRAY)).newline()
                .newline()
                .addField(text("Lieux"), text(getEntryCount(), NamedTextColor.WHITE))
                .get()));
    }

    private PagedMenuEntry createOwnerEntry(Player viewer, ShopOwner owner, String ownerName, List<Shop> shops) {
        long saleCount = shops.stream().filter(shop -> shop.getTerms().isSelling()).count();
        long buybackCount = shops.stream().filter(shop -> shop.getTerms().isBuying()).count();
        ItemStack icon = MarketMenuIcons.createIcon(shopOwnerDisplay.createOwnerBaseIcon(owner), shopOwnerDisplay.formatOwnerTitle(owner, ownerName),
                new ItemLoreBuilder()
                        .addField(text("En vente"), text(saleCount, NamedTextColor.GREEN))
                        .addField(text("En rachat"), text(buybackCount, NamedTextColor.AQUA))
                        .newline()
                        .action().append(text("Clique pour voir les shops", NamedTextColor.YELLOW)).newline()
                        .get());
        return new PagedMenuEntry(icon, () -> new ShopOwnerMenu(owner, shopOwnerDisplay.formatOwnerTitle(owner, ownerName), shops,
                shopOwnerTeleporter, marketMessageFormatter, this).open(viewer));
    }
}
