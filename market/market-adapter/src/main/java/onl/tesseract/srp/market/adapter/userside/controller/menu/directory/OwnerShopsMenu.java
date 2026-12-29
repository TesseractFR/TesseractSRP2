package onl.tesseract.srp.market.adapter.userside.controller.menu.directory;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.Menu;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenu;
import onl.tesseract.srp.common.adapter.userside.menu.PagedMenuEntry;
import onl.tesseract.srp.market.adapter.mapper.MaterialMapper;
import onl.tesseract.srp.market.adapter.userside.controller.menu.MarketMenuIcons;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.model.shop.GuildShopOwner;
import onl.tesseract.srp.market.domain.model.shop.PlayerShopOwner;
import onl.tesseract.srp.market.domain.model.shop.Shop;
import onl.tesseract.srp.market.domain.model.shop.ShopOwner;
import onl.tesseract.srp.market.domain.model.shop.ShopQuota;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopQuotaService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Comparator;
import java.util.List;

import static net.kyori.adventure.text.Component.text;

/**
 * Shops d'un seul propriétaire, ouverts depuis l'annuaire ou depuis le menu de son campement ou de sa guilde. Un clic
 * téléporte au spawn du campement ou de la guilde et repère le coffre.
 */
public class OwnerShopsMenu extends PagedMenu {
    private static final String CAMPEMENT_BACKGROUND_ID = "tesseract:shop_campement_menu";
    private static final String GUILD_BACKGROUND_ID = "tesseract:shop_guild_menu";
    private static final int BACK_COLUMN = 0;
    private static final int INFORMATION_COLUMN = 4;
    private static final int CLOSE_COLUMN = 8;

    private final ShopOwner owner;
    private final ShopDirectoryService shopDirectoryService;
    private final ShopQuotaService shopQuotaService;
    private final ShopOwnerTeleporter shopOwnerTeleporter;
    private final MarketMessageFormatter marketMessageFormatter;

    /** @param previous menu rouvert par le bouton de retour */
    OwnerShopsMenu(ShopOwner owner, ShopDirectoryService shopDirectoryService, ShopQuotaService shopQuotaService,
                   ShopOwnerTeleporter shopOwnerTeleporter, MarketMessageFormatter marketMessageFormatter, Menu previous) {
        super(ShopMenuTitle.create(switch (owner) {
            case PlayerShopOwner _ -> CAMPEMENT_BACKGROUND_ID;
            case GuildShopOwner _ -> GUILD_BACKGROUND_ID;
        }), previous);
        this.owner = owner;
        this.shopDirectoryService = shopDirectoryService;
        this.shopQuotaService = shopQuotaService;
        this.shopOwnerTeleporter = shopOwnerTeleporter;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    @Override
    protected List<PagedMenuEntry> createEntries(Player viewer) {
        return shopDirectoryService.findShopsByOwner(owner).stream()
                .sorted(Comparator.comparing(shop -> shop.getMaterial().value()))
                .flatMap(shop -> MaterialMapper.findMaterial(shop.getMaterial())
                        .map(material -> createShopEntry(viewer, shop, material)).stream())
                .toList();
    }

    @Override
    protected void placeButtonRow(Player viewer) {
        ShopQuota quota = shopQuotaService.getQuota(owner);
        addButton(buttonSlot(BACK_COLUMN), MarketMenuIcons.createBackIcon(), () -> previous.open(viewer));
        addButton(buttonSlot(INFORMATION_COLUMN), MarketMenuIcons.createInformationIcon(new ItemLoreBuilder()
                .addField(text(owner instanceof GuildShopOwner ? "Shops de la guilde" : "Tes shops"),
                        text(quota.ownedShops() + " / " + quota.maxShops(), NamedTextColor.WHITE))
                .newline()
                .append(text("Pour en créer un :", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Prends l'item à échanger en main", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Accroupis-toi devant un coffre", NamedTextColor.GRAY)).newline()
                .bullet().append(text("Fais un clic gauche dessus", NamedTextColor.GRAY)).newline()
                .get()));
        addButton(buttonSlot(CLOSE_COLUMN), MarketMenuIcons.createCloseIcon(), this::close);
    }

    private PagedMenuEntry createShopEntry(Player viewer, Shop shop, Material material) {
        Component price = marketMessageFormatter.formatPrice(shop.getTerms().unitPrice())
                .append(text(" l'unité", NamedTextColor.GRAY));
        ItemStack icon = MarketMenuIcons.createIcon(new ItemStack(material), Component.translatable(material, NamedTextColor.GOLD),
                new ItemLoreBuilder()
                        .addField(text(shop.getTerms().isSelling() ? "Vente" : "Rachat"), price)
                        .addField(text("Coffre"), text(shop.getLocation().x() + ", " + shop.getLocation().y() + ", "
                                + shop.getLocation().z(), NamedTextColor.WHITE))
                        .newline()
                        .action().append(text("Clique pour t'y rendre et le repérer", NamedTextColor.YELLOW)).newline()
                        .get());
        return new PagedMenuEntry(icon, () -> shopOwnerTeleporter.teleportToShop(viewer, shop));
    }
}
