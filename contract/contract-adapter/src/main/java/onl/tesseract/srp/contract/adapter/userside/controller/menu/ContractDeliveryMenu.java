package onl.tesseract.srp.contract.adapter.userside.controller.menu;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.menu.MenuSize;
import onl.tesseract.lib.translation.LanguageManager;
import onl.tesseract.srp.common.adapter.userside.menu.ItemAdderMenu;
import onl.tesseract.srp.common.adapter.userside.display.QualityDisplay;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.contract.adapter.userside.controller.message.ContractMessageFormatter;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import onl.tesseract.srp.contract.domain.model.contract.ContractClient;
import onl.tesseract.srp.contract.domain.model.exception.ContractException;
import onl.tesseract.srp.contract.domain.port.userside.ContractDeliveryService;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.BASE_SCROLL;
import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.BULLET;
import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.EXPIRATION_DATE_FORMAT;

/** Menu de confirmation de livraison, avec un aperçu du contrat et de ce que possède le joueur. */
public class ContractDeliveryMenu extends ItemAdderMenu {
    private static final String BACKGROUND_ID = "tesseract:contract_delivery_menu";
    private static final int TEXTURE_OFFSET = -8;

    private static final int CONFIRM_SLOT = 11;
    private static final int INFORMATION_SLOT = 13;
    private static final int CANCEL_SLOT = 15;
    private static final String MENU_KEY = "srp.contract.menu.delivery.";
    private static final String SCROLL_KEY = "srp.contract.scroll.";

    private final PlayerId playerId;
    private final ContractClient npc;
    private final Contract contract;
    private final ContractDeliveryService contractDeliveryService;
    private final ContractMessageFormatter contractMessageFormatter;

    public ContractDeliveryMenu(PlayerId playerId, ContractClient npc, Contract contract,
                                ContractDeliveryService contractDeliveryService,
                                ContractMessageFormatter contractMessageFormatter) {
        super(MenuSize.Three, BACKGROUND_ID, "", null, TEXTURE_OFFSET);
        this.playerId = playerId;
        this.npc = npc;
        this.contract = contract;
        this.contractDeliveryService = contractDeliveryService;
        this.contractMessageFormatter = contractMessageFormatter;
    }

    @Override
    public void placeButtons(Player viewer) {
        Locale locale = LanguageManager.getPlayerLocale(playerId.value());
        addConfirmButton(viewer, locale);
        addInformationButton(locale);
        addCancelButton(locale);
    }

    private void addInformationButton(Locale locale) {
        ItemStack scrollItem = new ItemBuilder(BASE_SCROLL)
                .lore(buildLore(locale))
                .name(LanguageManager.get(SCROLL_KEY + "name",
                        Map.of("material", StringUtils.capitalize(contract.material().value())), locale))
                .color(NamedTextColor.GOLD)
                .maxStackSize(1)
                .build();
        addButton(INFORMATION_SLOT, scrollItem);
    }

    private void addConfirmButton(Player viewer, Locale locale) {
        addButton(CONFIRM_SLOT, new ItemBuilder(Material.LIME_CONCRETE)
                .name(LanguageManager.get(MENU_KEY + "confirm.name", locale))
                .color(NamedTextColor.GREEN)
                .lore(new ItemLoreBuilder()
                        .append(LanguageManager.get(MENU_KEY + "confirm.items_removed", locale)
                                .color(NamedTextColor.GRAY))
                        .newline()
                        .append(LanguageManager.get(MENU_KEY + "confirm.reward_paid", locale)
                                .color(NamedTextColor.GRAY))
                        .get())
                .build(), event -> {
            close();
            deliver(viewer);
        });
    }

    private void deliver(Player viewer) {
        try {
            MoneyValue payment = contractDeliveryService.deliver(playerId, contract.id(), npc);
            viewer.sendMessage(contractMessageFormatter.formatNpcDeliverySucceeded(playerId, npc, payment));
        } catch (ContractException refusal) {
            viewer.sendMessage(contractMessageFormatter.formatNpcRefusal(playerId, npc, refusal));
        }
    }

    private void addCancelButton(Locale locale) {
        addButton(CANCEL_SLOT, new ItemBuilder(Material.RED_CONCRETE)
                .name(LanguageManager.get(MENU_KEY + "cancel.name", locale))
                .color(NamedTextColor.RED)
                .lore(new ItemLoreBuilder().append(LanguageManager.get(MENU_KEY + "cancel.keep_scroll", locale)
                        .color(NamedTextColor.GRAY)).get())
                .build(), event -> close());
    }

    private List<Component> buildLore(Locale locale) {
        QualityDisplay minimalQuality = QualityDisplay.from(contract.minimalQuality());
        int ownedQuantity = contractDeliveryService.countOwnedItems(playerId, contract);
        boolean hasEnoughItems = contractDeliveryService.hasEnoughItems(playerId, contract);
        String moneyBonus = contractDeliveryService.findMoneyBonus(playerId, contract)
                .map(bonus -> bonus.value().toPlainString())
                .orElse("0");
        return new ItemLoreBuilder()
                .append(LanguageManager.get(SCROLL_KEY + "type." + contract.type().name(), locale)
                        .color(NamedTextColor.DARK_GRAY))
                .append(" · " + StringUtils.capitalize(contract.client().name()), NamedTextColor.DARK_GRAY)
                .newline(2)
                .append(LanguageManager.get(SCROLL_KEY + "to_deliver", locale).color(NamedTextColor.GOLD))
                .newline()
                .append(BULLET, NamedTextColor.WHITE)
                .append(LanguageManager.get(SCROLL_KEY + "quantity", Map.of("quantity", contract.quantity()), locale)
                        .color(NamedTextColor.WHITE))
                .newline()
                .append(BULLET, NamedTextColor.WHITE)
                .append(LanguageManager.get(SCROLL_KEY + "minimal_quality", locale).color(NamedTextColor.WHITE))
                .append(" ", NamedTextColor.WHITE)
                .append(LanguageManager.get("quality." + contract.minimalQuality().name(), locale)
                        .color(minimalQuality.color()))
                .newline()
                .append(BULLET, hasEnoughItems ? NamedTextColor.GREEN : NamedTextColor.RED)
                .append(LanguageManager.get(MENU_KEY + "owned",
                                Map.of("owned", ownedQuantity, "quantity", contract.quantity()), locale)
                        .color(hasEnoughItems ? NamedTextColor.GREEN : NamedTextColor.RED))
                .newline(2)
                .append(LanguageManager.get(SCROLL_KEY + "reward", locale).color(NamedTextColor.GOLD))
                .newline()
                .append(BULLET, NamedTextColor.GREEN)
                .append(LanguageManager.get(SCROLL_KEY + "gain", Map.of("reward", contract.reward().value()), locale)
                        .color(NamedTextColor.GREEN))
                .newline()
                .append(BULLET, NamedTextColor.GREEN)
                .append(LanguageManager.get(MENU_KEY + "money_bonus", Map.of("bonus", moneyBonus), locale)
                        .color(NamedTextColor.GREEN))
                .newline(2)
                .append(LanguageManager.get(SCROLL_KEY + "expires_at",
                                Map.of("date", EXPIRATION_DATE_FORMAT.format(contract.expiresAt())), locale)
                        .color(NamedTextColor.RED))
                .get();
    }
}
