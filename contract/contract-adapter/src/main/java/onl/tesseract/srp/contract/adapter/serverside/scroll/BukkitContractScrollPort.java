package onl.tesseract.srp.contract.adapter.serverside.scroll;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.lib.itembuilder.ItemBuilder;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.contract.adapter.scroll.ContractScrollReader;
import onl.tesseract.srp.contract.adapter.serverside.yaml.ContractNpcNameConfig;
import onl.tesseract.srp.contract.adapter.userside.display.ContractScrollDisplay;
import onl.tesseract.srp.contract.domain.model.contract.Contract;
import onl.tesseract.srp.contract.domain.model.contract.ContractId;
import onl.tesseract.srp.contract.domain.model.contract.ContractType;
import onl.tesseract.srp.contract.domain.port.serverside.ContractScrollPort;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.BASE_SCROLL;
import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.CONTRACT_ID_KEY;
import static onl.tesseract.srp.contract.adapter.scroll.ContractScrollItems.EXPIRES_AT_KEY;

/**
 * Range les parchemins de contrat dans l'inventaire Bukkit des joueurs en ligne. Un parchemin est
 * reconnu par l'identifiant de contrat écrit dans ses données persistantes.
 */
@org.springframework.stereotype.Component
public class BukkitContractScrollPort implements ContractScrollPort {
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
                .map(onlinePlayer -> onlinePlayer.getInventory().addItem(buildScroll(contract)).isEmpty())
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

    private ItemStack buildScroll(Contract contract) {
        return new ItemBuilder(BASE_SCROLL)
                .lore(buildLore(contract))
                .name(ContractScrollDisplay.createName(contract))
                .persistData(CONTRACT_ID_KEY, PersistentDataType.LONG, contract.id().value())
                .persistData(EXPIRES_AT_KEY, PersistentDataType.LONG, contract.expiresAt().toEpochMilli())
                .maxStackSize(1)
                .build();
    }

    /** La description commune du parchemin, puis le PNJ à qui le livrer. */
    private List<Component> buildLore(Contract contract) {
        boolean isCraft = contract.type() == ContractType.CRAFT;
        return ContractScrollDisplay.createLore(contract)
                .newline(2)
                .append(contractNpcNameConfig.findNpcName(contract.client())
                        .map(npcName -> "» Apporte-le à " + npcName)
                        .orElse(isCraft ? "PNJ de la compétence" : "PNJ du métier"), NamedTextColor.YELLOW)
                .get();
    }
}
