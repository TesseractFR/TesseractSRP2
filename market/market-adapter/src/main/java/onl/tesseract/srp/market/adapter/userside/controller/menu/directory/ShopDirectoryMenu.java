package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuEntry;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuPages;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MenuLore;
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

/**
 * Annuaire des shops : les guildes puis les campements qui ont des shops. Un clic gauche ouvre les shops du lieu,
 * un clic droit téléporte à son spawn.
 */
public class ShopDirectoryMenu extends Menu {
    private static final int INFORMATION_COLUMN = 4;

    private final ShopDirectoryService shopDirectoryService;
    private final ShopOwnerNavigation shopOwnerNavigation;
    private final MarketMessageFormatter marketMessageFormatter;
    private int page;

    public ShopDirectoryMenu(ShopDirectoryService shopDirectoryService, ShopOwnerNavigation shopOwnerNavigation,
                             MarketMessageFormatter marketMessageFormatter) {
        super(MenuSize.Six, Component.text("Annuaire des shops"), null);
        this.shopDirectoryService = shopDirectoryService;
        this.shopOwnerNavigation = shopOwnerNavigation;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    @Override
    public void placeButtons(Player viewer) {
        Map<ShopOwner, List<Shop>> shopsByOwner = shopDirectoryService.findShopsGroupByOwner();
        // Le nom d'une guilde se cherche parmi toutes les guildes : on le lit une fois par lieu, pas à chaque comparaison du tri.
        Map<ShopOwner, String> ownerNames = new HashMap<>();
        shopsByOwner.keySet().forEach(owner -> ownerNames.put(owner, shopOwnerNavigation.getOwnerName(owner)));
        List<MarketMenuEntry> entries = shopsByOwner.entrySet().stream()
                .sorted(Comparator.comparing((Map.Entry<ShopOwner, List<Shop>> entry) -> entry.getKey() instanceof PlayerShopOwner)
                        .thenComparing(entry -> ownerNames.get(entry.getKey())))
                .map(entry -> createOwnerEntry(viewer, entry.getKey(), entry.getValue()))
                .toList();
        page = MarketMenuPages.place(this, entries, page, shownPage -> {
            page = shownPage;
            refresh(viewer);
        });
        addButton(MarketMenuPages.buttonSlot(INFORMATION_COLUMN), MarketMenuIcons.createInformationIcon(List.of(
                MenuLore.bullet("Les campements et les guildes qui ont des shops"),
                MenuLore.bullet("Ouvre un lieu pour voir ses ventes et ses rachats"),
                MenuLore.bullet("puis rends-toi sur place pour commercer"),
                Component.empty(),
                MenuLore.value("Lieux", String.valueOf(entries.size()), NamedTextColor.WHITE))));
    }

    private MarketMenuEntry createOwnerEntry(Player viewer, ShopOwner owner, List<Shop> shops) {
        long saleCount = shops.stream().filter(shop -> shop.getTerms().isSelling()).count();
        long buybackCount = shops.stream().filter(shop -> shop.getTerms().isBuying()).count();
        ItemStack icon = MarketMenuIcons.createIcon(shopOwnerNavigation.createOwnerBaseIcon(owner), shopOwnerNavigation.formatOwnerTitle(owner),
                List.of(MenuLore.value("En vente", String.valueOf(saleCount), NamedTextColor.GREEN),
                        MenuLore.value("En rachat", String.valueOf(buybackCount), NamedTextColor.AQUA),
                        Component.empty(),
                        MenuLore.action("Clic gauche pour voir les shops"),
                        MenuLore.action("Clic droit pour s'y téléporter")));
        return new MarketMenuEntry(icon, click -> {
            if (click.isRightClick()) {
                shopOwnerNavigation.teleport(viewer, owner);
            } else {
                new ShopOwnerMenu(owner, shops, shopOwnerNavigation, marketMessageFormatter, this).open(viewer);
            }
        });
    }
}
