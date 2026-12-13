package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuEntry;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuPages;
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
 * Annuaire des shops : les guildes puis les campements qui ont des shops. Un clic gauche ouvre les shops du lieu,
 * un clic droit téléporte à son spawn.
 */
public class ShopDirectoryMenu extends Menu {
    private static final int INFORMATION_COLUMN = 4;

    private final ShopDirectoryService shopDirectoryService;
    private final ShopOwnerDisplay shopOwnerDisplay;
    private final ShopOwnerTeleporter shopOwnerTeleporter;
    private final MarketMessageFormatter marketMessageFormatter;
    private int page;

    public ShopDirectoryMenu(ShopDirectoryService shopDirectoryService, ShopOwnerDisplay shopOwnerDisplay,
                             ShopOwnerTeleporter shopOwnerTeleporter, MarketMessageFormatter marketMessageFormatter) {
        super(MenuSize.Six, Component.text("Annuaire des shops"), null);
        this.shopDirectoryService = shopDirectoryService;
        this.shopOwnerDisplay = shopOwnerDisplay;
        this.shopOwnerTeleporter = shopOwnerTeleporter;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    @Override
    public void placeButtons(Player viewer) {
        Map<ShopOwner, List<Shop>> shopsByOwner = shopDirectoryService.findShopsGroupByOwner();
        Map<ShopOwner, String> ownerNames = new HashMap<>();
        shopsByOwner.keySet().forEach(owner -> ownerNames.put(owner, shopOwnerDisplay.getOwnerName(owner)));
        List<MarketMenuEntry> entries = shopsByOwner.entrySet().stream()
                .sorted(Comparator.comparing((Map.Entry<ShopOwner, List<Shop>> entry) -> entry.getKey() instanceof PlayerShopOwner)
                        .thenComparing(entry -> ownerNames.get(entry.getKey())))
                .map(entry -> createOwnerEntry(viewer, entry.getKey(), ownerNames.get(entry.getKey()), entry.getValue()))
                .toList();
        page = MarketMenuPages.place(this, entries, page, shownPage -> {
            page = shownPage;
            refresh(viewer);
        });
        addButton(MarketMenuPages.buttonSlot(INFORMATION_COLUMN), MarketMenuIcons.createInformationIcon(new ItemLoreBuilder()
                .bullet().append(text("Les campements et les guildes qui ont des shops", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Ouvre un lieu pour voir ses ventes et ses rachats", NamedTextColor.GRAY)).newline()
                .bullet().append(text("puis rends-toi sur place pour commercer", NamedTextColor.GRAY)).newline()
                .newline()
                .addField(text("Lieux"), text(entries.size(), NamedTextColor.WHITE))
                .get()));
    }

    private MarketMenuEntry createOwnerEntry(Player viewer, ShopOwner owner, String ownerName, List<Shop> shops) {
        long saleCount = shops.stream().filter(shop -> shop.getTerms().isSelling()).count();
        long buybackCount = shops.stream().filter(shop -> shop.getTerms().isBuying()).count();
        ItemStack icon = MarketMenuIcons.createIcon(ShopOwnerDisplay.createOwnerBaseIcon(owner), ShopOwnerDisplay.formatOwnerTitle(owner, ownerName),
                new ItemLoreBuilder()
                        .addField(text("En vente"), text(saleCount, NamedTextColor.GREEN))
                        .addField(text("En rachat"), text(buybackCount, NamedTextColor.AQUA))
                        .newline()
                        .action().append(text("Clic gauche pour voir les shops", NamedTextColor.YELLOW)).newline()
                        .action().append(text("Clic droit pour s'y téléporter", NamedTextColor.YELLOW)).newline()
                        .get());
        return new MarketMenuEntry(icon, click -> {
            if (click.isRightClick()) {
                shopOwnerTeleporter.teleport(viewer, owner);
            } else {
                new ShopOwnerMenu(owner, ownerName, shops, shopOwnerTeleporter, marketMessageFormatter, this).open(viewer);
            }
        });
    }
}
