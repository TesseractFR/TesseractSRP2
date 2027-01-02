package onl.tesseract.srp.market.adapter.userside.controller.command;

import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.CommandBody;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.srp.common.adapter.SrpCommandInstanceProvider;
import onl.tesseract.srp.market.adapter.userside.controller.menu.directory.ShopDirectoryMenu;
import onl.tesseract.srp.market.adapter.userside.controller.menu.directory.ShopOwnerDisplay;
import onl.tesseract.srp.market.adapter.userside.controller.menu.directory.ShopOwnerTeleporter;
import onl.tesseract.srp.market.adapter.userside.controller.menu.directory.ShopsMenuFactory;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopQuotaService;
import onl.tesseract.srp.territory.domain.port.userside.guild.GuildService;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

/** Commande {@code /shops} : ouvre l'annuaire des shops de campement et de guilde. */
@Component
@Command(name = "shops", playerOnly = true)
public class ShopDirectoryCommand extends CommandContext {

    private final ShopDirectoryService shopDirectoryService;
    private final ShopQuotaService shopQuotaService;
    private final ShopsMenuFactory shopsMenuFactory;
    private final GuildService guildService;
    private final ShopOwnerDisplay shopOwnerDisplay;
    private final ShopOwnerTeleporter shopOwnerTeleporter;
    private final MarketMessageFormatter marketMessageFormatter;

    public ShopDirectoryCommand(SrpCommandInstanceProvider provider, ShopDirectoryService shopDirectoryService,
                                ShopQuotaService shopQuotaService, ShopsMenuFactory shopsMenuFactory,
                                GuildService guildService, ShopOwnerDisplay shopOwnerDisplay, ShopOwnerTeleporter shopOwnerTeleporter,
                                MarketMessageFormatter marketMessageFormatter) {
        super(provider);
        this.shopDirectoryService = shopDirectoryService;
        this.shopQuotaService = shopQuotaService;
        this.shopsMenuFactory = shopsMenuFactory;
        this.guildService = guildService;
        this.shopOwnerDisplay = shopOwnerDisplay;
        this.shopOwnerTeleporter = shopOwnerTeleporter;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    @CommandBody
    public void openDirectory(Player sender) {
        new ShopDirectoryMenu(shopDirectoryService, shopQuotaService, shopsMenuFactory, guildService, shopOwnerDisplay,
                shopOwnerTeleporter, marketMessageFormatter).open(sender);
    }
}
