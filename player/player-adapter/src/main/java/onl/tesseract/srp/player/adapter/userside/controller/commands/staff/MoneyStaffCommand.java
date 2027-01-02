package onl.tesseract.srp.player.adapter.userside.controller.commands.staff;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.commandBuilder.annotation.Argument;
import onl.tesseract.commandBuilder.annotation.Command;
import onl.tesseract.lib.command.argument.IntegerCommandArgument;
import onl.tesseract.lib.command.argument.OfflineUUIDPlayerArg;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.player.adapter.userside.controller.message.PlayerMoneyFormatter;
import onl.tesseract.srp.player.domain.port.userside.PlayerMoneyService;
import org.bukkit.command.CommandSender;

@Command(name = "money")
@org.springframework.stereotype.Component
public class MoneyStaffCommand {
    private final PlayerMoneyService playerMoneyService;
    private final PlayerMoneyFormatter playerMoneyFormatter;

    public MoneyStaffCommand(PlayerMoneyService playerMoneyService, PlayerMoneyFormatter playerMoneyFormatter) {
        this.playerMoneyService = playerMoneyService;
        this.playerMoneyFormatter = playerMoneyFormatter;
    }

    @Command(name = "get")
    public void get(CommandSender sender, @Argument("player") OfflineUUIDPlayerArg playerArg) {
        MoneyValue balance = playerMoneyService.getBalance(new PlayerId(playerArg.get().getUniqueId()));
        sender.sendMessage(Component.text(playerMoneyFormatter.formatAmount(balance) + " Lys"));
    }

    @Command(name = "give", description = "Donner de l'argent à un joueur")
    public void giveMoney(@Argument("player") OfflineUUIDPlayerArg playerArg, @Argument("amount") IntegerCommandArgument amountArg, CommandSender sender) {
        if (amountArg.get() <= 0) {
            sender.sendMessage(Component.text("Le montant doit être strictement positif", NamedTextColor.RED));
            return;
        }
        playerMoneyService.addMoneyAsStaff(new PlayerId(playerArg.get().getUniqueId()), MoneyValue.of(amountArg.get()));
        sender.sendMessage(Component.text( "Argent ajouté",NamedTextColor.GREEN));
    }

    @Command(name = "take", description = "Retirer de l'argent à un joueur")
    public void takeMoney(@Argument("player") OfflineUUIDPlayerArg playerArg, @Argument("amount") IntegerCommandArgument amountArg, CommandSender sender) {
        if (amountArg.get() <= 0) {
            sender.sendMessage(Component.text("Le montant doit être strictement positif", NamedTextColor.RED));
            return;
        }
        boolean result = playerMoneyService.removeMoneyAsStaff(new PlayerId(playerArg.get().getUniqueId()), MoneyValue.of(amountArg.get()));
        if (result) {
            sender.sendMessage(Component.text( "Argent retiré",NamedTextColor.GREEN));
        } else {
            sender.sendMessage(Component.text( "Le joueur n'a pas assez d'argent",NamedTextColor.RED));
        }
    }
}

