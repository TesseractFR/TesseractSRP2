package onl.tesseract.srp.contract.adapter.serverside.scroll;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.lib.itembuilder.ItemLoreBuilder;
import onl.tesseract.lib.translation.LanguageManager;
import onl.tesseract.srp.common.adapter.userside.display.QualityDisplay;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.contract.adapter.scroll.ContractScrollReader;
import onl.tesseract.srp.contract.adapter.serverside.yaml.ContractNpcNameConfig;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import onl.tesseract.srp.contract.domain.model.contract.ContractId;
import onl.tesseract.srp.contract.domain.port.serverside.ContractScrollPort;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.BASE_SCROLL;
import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.BULLET;
import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.CONTRACT_ID_KEY;
import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.EXPIRATION_DATE_FORMAT;
import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.EXPIRES_AT_KEY;

/**
 * Range les parchemins de contrat dans l'inventaire Bukkit des joueurs en ligne. Un parchemin est
 * reconnu par l'identifiant de contrat écrit dans ses données persistantes.
 */
@org.springframework.stereotype.Component
public class BukkitContractScrollPort implements ContractScrollPort {
    private static final String SCROLL_KEY = "srp.contract.scroll.";
    private final ContractNpcNameConfig contractNpcNameConfig;

    public BukkitContractScrollPort(ContractNpcNameConfig contractNpcNameConfig) {
        this.contractNpcNameConfig = contractNpcNameConfig;
    }

    @Override
    public boolean canReceiveScroll(PlayerId player) {
        return findOnlinePlayer(player)
                .map(onlinePlayer -> onlinePlayer.getInventory().firstEmpty() != -1)
                .orElse(false);
    }

    @Override
    public boolean giveScroll(PlayerId player, Contract contract) {
        return findOnlinePlayer(player)
                .map(onlinePlayer -> onlinePlayer.getInventory().addItem(buildScroll(player, contract)).isEmpty())
                .orElse(false);
    }

    @Override
    public boolean hasScroll(PlayerId player, ContractId contractId) {
        return findOnlinePlayer(player)
                .flatMap(onlinePlayer -> findScrollSlot(onlinePlayer.getInventory(), contractId))
                .isPresent();
    }

    @Override
    public boolean removeScroll(PlayerId player, ContractId contractId) {
        Optional<PlayerInventory> inventory = findOnlinePlayer(player).map(Player::getInventory);
        Optional<Integer> slot = inventory.flatMap(playerInventory -> findScrollSlot(playerInventory, contractId));
        slot.ifPresent(scrollSlot -> inventory.ifPresent(playerInventory -> playerInventory.setItem(scrollSlot, null)));
        return slot.isPresent();
    }

    @Override
    public List<ContractId> findScrollsByPlayer(PlayerId player) {
        return findOnlinePlayer(player).stream()
                .flatMap(onlinePlayer -> Arrays.stream(onlinePlayer.getInventory().getContents()))
                .map(ContractScrollReader::readContractId)
                .flatMap(Optional::stream)
                .distinct()
                .toList();
    }

    private static Optional<Player> findOnlinePlayer(PlayerId player) {
        return Optional.ofNullable(Bukkit.getPlayer(player.value()));
    }

    private static Optional<Integer> findScrollSlot(PlayerInventory inventory, ContractId contractId) {
        ItemStack[] contents = inventory.getContents();
        return IntStream.range(0, contents.length)
                .filter(slot -> ContractScrollReader.readContractId(contents[slot]).filter(contractId::equals).isPresent())
                .boxed()
                .findFirst();
    }

    /**
     * Le texte du parchemin est écrit dans la langue de l'acheteur au moment de l'achat : il ne suit pas
     * un changement de langue ultérieur, ce qui reste acceptable vu la courte durée de vie d'un contrat.
     */
    private ItemStack buildScroll(PlayerId owner, Contract contract) {
        Locale locale = LanguageManager.getPlayerLocale(owner.value());
        return new ItemBuilder(BASE_SCROLL)
                .lore(buildLore(contract, locale))
                .name(LanguageManager.get(SCROLL_KEY + "name",
                        Map.of("material", StringUtils.capitalize(contract.material().value())), locale))
                .color(NamedTextColor.GOLD)
                .persistData(CONTRACT_ID_KEY, PersistentDataType.LONG, contract.id().value())
                .persistData(EXPIRES_AT_KEY, PersistentDataType.LONG, contract.expiresAt().toEpochMilli())
                .maxStackSize(1)
                .build();
    }

    private List<Component> buildLore(Contract contract, Locale locale) {
        QualityDisplay minimalQuality = QualityDisplay.from(contract.minimalQuality());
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
                .newline(2)
                .append(LanguageManager.get(SCROLL_KEY + "reward", locale).color(NamedTextColor.GOLD))
                .newline()
                .append(BULLET, NamedTextColor.GREEN)
                .append(LanguageManager.get(SCROLL_KEY + "gain", Map.of("reward", contract.reward().value()), locale)
                        .color(NamedTextColor.GREEN))
                .newline(2)
                .append(LanguageManager.get(SCROLL_KEY + "expires_at",
                                Map.of("date", EXPIRATION_DATE_FORMAT.format(contract.expiresAt())), locale)
                        .color(NamedTextColor.RED))
                .newline()
                .newline()
                .append(contractNpcNameConfig.findNpcName(contract.client())
                        .map(npcName -> LanguageManager.get(SCROLL_KEY + "bring_to", Map.of("npc", npcName), locale))
                        .orElseGet(() -> LanguageManager.get(
                                SCROLL_KEY + "bring_to_default." + contract.type().name(), locale))
                        .color(NamedTextColor.YELLOW))
                .get();
    }
}
