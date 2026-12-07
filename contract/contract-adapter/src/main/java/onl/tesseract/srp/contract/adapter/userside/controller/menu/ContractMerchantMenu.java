package onl.tesseract.srp.contract.adapter.userside.controller.menu;

import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.translation.LanguageManager;
import onl.tesseract.srp.common.adapter.userside.menu.CustomMenuButton;
import onl.tesseract.srp.common.adapter.userside.menu.ItemAdderMenu;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.contract.adapter.userside.controller.message.ContractMessageFormatter;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import onl.tesseract.srp.contract.domain.model.exception.ContractException;
import onl.tesseract.srp.contract.domain.port.userside.ContractPurchaseService;
import onl.tesseract.srp.contract.domain.port.userside.ContractTicketService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;
import java.util.Map;

import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.BASE_SCROLL;
import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.BULLET;

/** Menu du marchand permettant de consulter ses tickets et d'acheter un parchemin de contrat. */
public class ContractMerchantMenu extends ItemAdderMenu {
    private static final String BACKGROUND_ID = "tesseract:contract_merchant_menu";
    private static final int TEXTURE_OFFSET = -8;
    private static final int MAX_STACK_SIZE = 64;
    private static final String KEY = "srp.contract.menu.merchant.";

    private static final int TICKETS_SLOT = 11;
    private static final int BUY_SLOT = 13;
    private static final int INFORMATION_SLOT = 15;

    private final PlayerId playerId;
    private final ContractPurchaseService contractPurchaseService;
    private final ContractTicketService contractTicketService;
    private final ContractMessageFormatter contractMessageFormatter;

    public ContractMerchantMenu(PlayerId playerId, ContractPurchaseService contractPurchaseService,
                                ContractTicketService contractTicketService,
                                ContractMessageFormatter contractMessageFormatter) {
        super(MenuSize.Three, BACKGROUND_ID, "", null, TEXTURE_OFFSET);
        this.playerId = playerId;
        this.contractPurchaseService = contractPurchaseService;
        this.contractTicketService = contractTicketService;
        this.contractMessageFormatter = contractMessageFormatter;
    }

    @Override
    public void placeButtons(Player viewer) {
        Locale locale = LanguageManager.getPlayerLocale(playerId.value());
        int tickets = contractTicketService.getTickets(playerId);
        addTicketsButton(tickets, locale);
        addBuyButton(viewer, tickets, locale);
        addInformationButton(locale);
    }

    private void addTicketsButton(int tickets, Locale locale) {
        ItemStack icon = new ItemBuilder(Material.NAME_TAG)
                .name(LanguageManager.get(KEY + "tickets.name", locale))
                .color(NamedTextColor.GOLD)
                .lore(new ItemLoreBuilder()
                        .append(LanguageManager.get(KEY + "tickets.remaining", Map.of("tickets", tickets), locale)
                                .color(tickets > 0 ? NamedTextColor.GREEN : NamedTextColor.RED))
                        .newline()
                        .append(LanguageManager.get(KEY + "tickets.daily_quota",
                                Map.of("quota", contractTicketService.getDailyQuota(playerId)), locale)
                                .color(NamedTextColor.WHITE))
                        .get())
                .amount(Math.clamp(tickets, 1, MAX_STACK_SIZE))
                .build();
        addButton(TICKETS_SLOT, icon);
    }

    private void addBuyButton(Player viewer, int tickets, Locale locale) {
        boolean hasTicket = tickets > 0;
        ItemStack icon = new ItemBuilder(BASE_SCROLL)
                .name(LanguageManager.get(KEY + "buy.name", locale))
                .color(NamedTextColor.GOLD)
                .lore(new ItemLoreBuilder()
                        .append(LanguageManager.get(KEY + "buy.description", locale).color(NamedTextColor.GRAY))
                        .newline(2)
                        .append(LanguageManager.get(KEY + "buy.cost", locale)
                                .color(hasTicket ? NamedTextColor.GREEN : NamedTextColor.RED))
                        .newline(2)
                        .append(LanguageManager.get(KEY + (hasTicket ? "buy.click" : "buy.no_ticket_left"), locale)
                                .color(hasTicket ? NamedTextColor.YELLOW : NamedTextColor.RED))
                        .get())
                .build();
        addButton(BUY_SLOT, icon, event -> {
            buyScroll(viewer);
            new ContractMerchantMenu(playerId, contractPurchaseService, contractTicketService, contractMessageFormatter)
                    .open(viewer);
        });
    }

    private void buyScroll(Player viewer) {
        try {
            Contract contract = contractPurchaseService.buyScroll(playerId);
            viewer.sendMessage(contractMessageFormatter.formatPurchaseSucceeded(playerId, contract,
                    contractTicketService.getTickets(playerId)));
        } catch (ContractException refusal) {
            viewer.sendMessage(contractMessageFormatter.formatRefusal(playerId, refusal));
        }
    }

    private void addInformationButton(Locale locale) {
        ItemStack icon = new ItemBuilder(getCustomButtonItemStack(CustomMenuButton.MENU_INFORMATION_BUTTON))
                .name(LanguageManager.get(KEY + "information.name", locale))
                .color(NamedTextColor.GOLD)
                .lore(new ItemLoreBuilder()
                        .append(BULLET, NamedTextColor.GRAY)
                        .append(LanguageManager.get(KEY + "information.daily_quota", locale).color(NamedTextColor.GRAY))
                        .newline()
                        .append(BULLET, NamedTextColor.GRAY)
                        .append(LanguageManager.get(KEY + "information.bring_to_npc", locale)
                                .color(NamedTextColor.GRAY))
                        .newline()
                        .append(BULLET, NamedTextColor.GRAY)
                        .append(LanguageManager.get(KEY + "information.single_delivery", locale)
                                .color(NamedTextColor.GRAY))
                        .newline()
                        .append(BULLET, NamedTextColor.GRAY)
                        .append(LanguageManager.get(KEY + "information.expiration", locale).color(NamedTextColor.GRAY))
                        .get())
                .build();
        addButton(INFORMATION_SLOT, icon);
    }
}
