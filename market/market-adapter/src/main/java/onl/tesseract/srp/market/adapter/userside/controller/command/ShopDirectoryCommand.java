package onl.tesseract.srp.market.adapter.userside.controller.command;

import onl.tesseract.commandBuilder.CommandContext;
import onl.tesseract.commandBuilder.annotation.CommandBody;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.srp.common.adapter.SrpCommandInstanceProvider;
import onl.tesseract.srp.market.adapter.userside.controller.menu.directory.ShopDirectoryMenu;
import onl.tesseract.srp.market.adapter.userside.controller.menu.directory.ShopOwnerDisplay;
import onl.tesseract.srp.market.adapter.userside.controller.menu.directory.ShopOwnerTeleporter;
import onl.tesseract.srp.market.adapter.userside.controller.message.MarketMessageFormatter;
import onl.tesseract.srp.market.domain.port.userside.shop.ShopDirectoryService;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

/** Commande {@code /shops} : ouvre l'annuaire des shops de campement et de guilde. */
@Component
@Command(name = "shops", playerOnly = true)
public class ShopDirectoryCommand extends CommandContext {

    private final ShopDirectoryService shopDirectoryService;
    private final ShopOwnerDisplay shopOwnerDisplay;
    private final ShopOwnerTeleporter shopOwnerTeleporter;
    private final MarketMessageFormatter marketMessageFormatter;

    public ShopDirectoryCommand(SrpCommandInstanceProvider provider, ShopDirectoryService shopDirectoryService,
                                ShopOwnerDisplay shopOwnerDisplay, ShopOwnerTeleporter shopOwnerTeleporter,
                                MarketMessageFormatter marketMessageFormatter) {
        super(provider);
        this.shopDirectoryService = shopDirectoryService;
        this.shopOwnerDisplay = shopOwnerDisplay;
        this.shopOwnerTeleporter = shopOwnerTeleporter;
        this.marketMessageFormatter = marketMessageFormatter;
    }

    @CommandBody
    public void openDirectory(Player sender) {
        new ShopDirectoryMenu(shopDirectoryService, shopOwnerDisplay, shopOwnerTeleporter, marketMessageFormatter).open(sender);
    }
}
