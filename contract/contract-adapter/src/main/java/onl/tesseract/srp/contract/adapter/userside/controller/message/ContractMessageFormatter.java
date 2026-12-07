package onl.tesseract.srp.contract.adapter.userside.controller.message;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import onl.tesseract.lib.translation.LanguageManager;
import onl.tesseract.srp.common.domain.model.MoneyValue;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.contract.adapter.serverside.yaml.ContractNpcNameConfig;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import onl.tesseract.srp.contract.domain.model.contract.ContractClient;
import onl.tesseract.srp.contract.domain.model.exception.ContractException;
import onl.tesseract.srp.contract.domain.model.exception.ContractExpiredException;
import onl.tesseract.srp.contract.domain.model.exception.ContractNotFoundException;
import onl.tesseract.srp.contract.domain.model.exception.ContractScrollNotOwnedException;
import onl.tesseract.srp.contract.domain.model.exception.InvalidTicketAmountException;
import onl.tesseract.srp.contract.domain.model.exception.MissingContractItemsException;
import onl.tesseract.srp.contract.domain.model.exception.NoContractAvailableException;
import onl.tesseract.srp.contract.domain.model.exception.NoContractTicketLeftException;
import onl.tesseract.srp.contract.domain.model.exception.NotEnoughMaterialException;
import onl.tesseract.srp.contract.domain.model.exception.PaymentFailedException;
import onl.tesseract.srp.contract.domain.model.exception.ScrollInventoryFullException;
import onl.tesseract.srp.contract.domain.model.exception.WrongContractClientException;
import org.apache.commons.lang3.StringUtils;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static onl.tesseract.srp.common.adapter.SrpChatFormats.STAFF_CHAT_ERROR;
import static onl.tesseract.srp.common.adapter.SrpChatFormats.STAFF_CHAT_FORMAT;
import static onl.tesseract.srp.common.adapter.SrpChatFormats.STAFF_CHAT_SUCCESS;
import static onl.tesseract.srp.contract.adapter.userside.controller.message.ContractChatFormats.contractChatError;
import static onl.tesseract.srp.contract.adapter.userside.controller.message.ContractChatFormats.contractChatFormat;
import static onl.tesseract.srp.contract.adapter.userside.controller.message.ContractChatFormats.contractChatSuccess;

/**
 * Formate les messages de contrat affichés aux joueurs et au staff, dont la traduction des refus
 * métier. Lors d'une livraison, c'est le PNJ qui parle, avec plusieurs répliques tirées au hasard.
 * Chaque message est rédigé dans la langue de son destinataire (clés {@code srp.contract.*}).
 */
@org.springframework.stereotype.Component
public class ContractMessageFormatter {
    private static final String KEY = "srp.contract.";

    private final ContractNpcNameConfig contractNpcNameConfig;

    public ContractMessageFormatter(ContractNpcNameConfig contractNpcNameConfig) {
        this.contractNpcNameConfig = contractNpcNameConfig;
    }

    // ---- Chat du module

    public Component formatPurchaseSucceeded(PlayerId recipient, Contract contract, int ticketsLeft) {
        Locale locale = LanguageManager.getPlayerLocale(recipient.value());
        return contractChatSuccess(locale).append(text("purchase.succeeded", Map.of(
                "quantity", contract.quantity(),
                "material", contract.material().value(),
                "client", contract.client().name(),
                "quality", contract.minimalQuality(),
                "reward", contract.reward().value(),
                "tickets", ticketsLeft), locale));
    }

    public Component formatTickets(PlayerId recipient, int tickets, int dailyQuota) {
        Locale locale = LanguageManager.getPlayerLocale(recipient.value());
        return contractChatFormat(locale).append(text("tickets.show",
                Map.of("tickets", tickets, "quota", dailyQuota), locale));
    }

    public Component formatScrollsExpired(PlayerId recipient, int count) {
        Locale locale = LanguageManager.getPlayerLocale(recipient.value());
        String key = count == 1 ? "scroll.expired.one" : "scroll.expired.many";
        return contractChatError(locale).append(text(key, Map.of("count", count), locale));
    }

    /** Traduit un refus métier en message de chat. Le switch est exhaustif grâce à la hiérarchie scellée. */
    public Component formatRefusal(PlayerId recipient, ContractException exception) {
        Locale locale = LanguageManager.getPlayerLocale(recipient.value());
        return switch (exception) {
            case NoContractTicketLeftException ignored -> refusal("no_ticket_left", locale);
            case ScrollInventoryFullException ignored -> refusal("inventory_full", locale);
            case NoContractAvailableException ignored -> refusal("no_contract_available", locale);
            case ContractNotFoundException ignored -> refusal("contract_not_found", locale);
            case ContractExpiredException ignored -> refusal("contract_expired", locale);
            case WrongContractClientException refusal -> contractChatError(locale).append(text("refusal.wrong_client",
                    Map.of("client", refusal.getExpectedClient().name()), locale));
            case ContractScrollNotOwnedException ignored -> refusal("scroll_not_owned", locale);
            case MissingContractItemsException refusal -> contractChatError(locale).append(text("refusal.missing_items",
                    Map.of("missing", refusal.getMissingQuantity()), locale));
            case NotEnoughMaterialException ignored -> refusal("not_enough_material", locale);
            case PaymentFailedException ignored -> refusal("payment_failed", locale);
            case InvalidTicketAmountException ignored ->
                    STAFF_CHAT_ERROR.append(text("refusal.invalid_ticket_amount", locale));
        };
    }

    // ---- Dialogues du PNJ lors d'une livraison

    public Component formatNpcDeliverySucceeded(PlayerId recipient, ContractClient npc, MoneyValue payment) {
        Locale locale = LanguageManager.getPlayerLocale(recipient.value());
        return npcSays(npc, npcLine("delivery_succeeded", Map.of("amount", payment.value()), locale));
    }

    public Component formatNpcNoScrollInHand(PlayerId recipient, ContractClient npc) {
        return npcSays(npc, npcLine("no_scroll_in_hand", LanguageManager.getPlayerLocale(recipient.value())));
    }

    public Component formatNpcInvalidScroll(PlayerId recipient, ContractClient npc) {
        return npcSays(npc, npcLine("invalid_scroll", LanguageManager.getPlayerLocale(recipient.value())));
    }

    /** Les refus propres à la livraison sont dits par le PNJ ; les autres passent par le chat du module. */
    public Component formatNpcRefusal(PlayerId recipient, ContractClient npc, ContractException exception) {
        Locale locale = LanguageManager.getPlayerLocale(recipient.value());
        return switch (exception) {
            case ContractNotFoundException ignored -> npcSays(npc, npcLine("invalid_scroll", locale));
            case WrongContractClientException ignored -> npcSays(npc, npcLine("wrong_client", locale));
            case ContractExpiredException ignored -> npcSays(npc, npcLine("contract_expired", locale));
            case ContractScrollNotOwnedException ignored -> npcSays(npc, npcLine("no_scroll_in_hand", locale));
            case MissingContractItemsException refusal -> npcSays(npc, npcLine("missing_items",
                    Map.of("missing", refusal.getMissingQuantity()), locale));
            default -> formatRefusal(recipient, exception);
        };
    }

    // ---- Staff

    public Component formatStaffTicketsGiven(PlayerId recipient, String targetName, int amount) {
        Locale locale = LanguageManager.getPlayerLocale(recipient.value());
        return STAFF_CHAT_SUCCESS.append(text("staff.tickets_given",
                Map.of("amount", amount, "target", targetName), locale));
    }

    public Component formatStaffTickets(PlayerId recipient, String targetName, int tickets, int dailyQuota) {
        Locale locale = LanguageManager.getPlayerLocale(recipient.value());
        return STAFF_CHAT_FORMAT.append(text("staff.tickets_show",
                Map.of("target", targetName, "tickets", tickets, "quota", dailyQuota), locale));
    }

    // ---- Mise en forme

    private Component npcSays(ContractClient npc, Component line) {
        String npcName = contractNpcNameConfig.findNpcName(npc).orElseGet(() -> StringUtils.capitalize(npc.name()));
        return Component.empty()
                .append(Component.text(npcName, NamedTextColor.GOLD, TextDecoration.BOLD))
                .append(Component.text(" » ", NamedTextColor.DARK_GRAY))
                .append(line.colorIfAbsent(NamedTextColor.WHITE));
    }

    private static Component refusal(String reason, Locale locale) {
        return contractChatError(locale).append(text("refusal." + reason, locale));
    }

    /**
     * Réplique du PNJ tirée au hasard parmi les clés numérotées {@code npc.<situation>.1}, {@code .2}…
     * Les variantes sont comptées dans la langue du joueur, sinon dans la langue par défaut : un traducteur
     * peut en ajouter ou en retirer sans toucher au code, et une langue n'emprunte pas les répliques d'une autre.
     */
    private static Component npcLine(String situation, Map<String, ?> params, Locale locale) {
        String baseKey = KEY + "npc." + situation + ".";
        int count = countVariants(baseKey, locale);
        if (count == 0) {
            count = countVariants(baseKey, LanguageManager.getDefaultLocale());
        }
        int chosen = count == 0 ? 1 : ThreadLocalRandom.current().nextInt(count) + 1;
        return LanguageManager.get(baseKey + chosen, params, locale);
    }

    private static int countVariants(String baseKey, Locale locale) {
        Map<String, String> texts = LanguageManager.getLanguages().getOrDefault(locale, Map.of());
        int count = 0;
        while (texts.containsKey(baseKey + (count + 1))) {
            count++;
        }
        return count;
    }

    private static Component npcLine(String situation, Locale locale) {
        return npcLine(situation, Map.of(), locale);
    }

    private static Component text(String key, Map<String, ?> params, Locale locale) {
        return LanguageManager.get(KEY + key, params, locale);
    }

    private static Component text(String key, Locale locale) {
        return LanguageManager.get(KEY + key, locale);
    }
}
