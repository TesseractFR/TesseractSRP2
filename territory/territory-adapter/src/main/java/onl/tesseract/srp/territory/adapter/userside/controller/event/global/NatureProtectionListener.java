package onl.tesseract.srp.territory.adapter.userside.controller.event.global;

import dev.lone.itemsadder.api.CustomStack;
import net.kyori.adventure.text.Component;
import onl.tesseract.srp.common.adapter.SrpChatFormats;
import onl.tesseract.srp.common.adapter.mapper.ChunkCoordMapper;
import onl.tesseract.srp.common.domain.model.world.SrpWorld;
import onl.tesseract.srp.common.domain.model.world.WorldName;
import onl.tesseract.srp.territory.domain.port.userside.campement.CampementService;
import onl.tesseract.srp.territory.domain.port.userside.guild.GuildService;
import org.bukkit.Chunk;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.entity.*;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.Optional;

@org.springframework.stereotype.Component
public class NatureProtectionListener extends ChunkProtectionListener {
    private static final String COMMISSION_BOARD_ITEM_ID = "tesseract:commission_board";
    private static final String STAFF_PERMISSION = "staff";

    private final CampementService campementService;
    private final GuildService guildService;

    public NatureProtectionListener(CampementService campementService, GuildService guildService, Plugin plugin) {
        super(plugin);
        this.campementService = campementService;
        this.guildService = guildService;
    }

    @Override
    public boolean hasProcessingResponsibility(Chunk chunk) {
        var chunkCoord = ChunkCoordMapper.toChunkCoord(chunk);
        return campementService.getByChunk(chunkCoord) == null && guildService.getByChunk(chunkCoord) == null;
    }

    @Override
    public Component getProtectionMessage(Chunk chunk) {
        Component prefix = SrpWorld.findByWorldName(new WorldName(chunk.getWorld().getName()))
                .map(this::protectionMessagePrefix)
                .orElse(Component.text(""));
        return prefix.append(Component.text("Tu ne peux pas interagir dans la nature."));
    }

    private Component protectionMessagePrefix(SrpWorld world) {
        return switch (world) {
            case GuildWorld -> SrpChatFormats.GUILD_CHAT_ERROR;
            case Elysea -> SrpChatFormats.CAMPEMENT_CHAT_ERROR;
            default -> Component.text("");
        };
    }

    // TODO : réserver cette possibilité à certains grades staff quand ils existeront, tous ne l'auront pas
    @Override
    public boolean canPlaceBlock(Player player, Block block) {
        return player.hasPermission(STAFF_PERMISSION) && isHoldingCommissionBoard(player);
    }

    private boolean isHoldingCommissionBoard(Player player) {
        return Optional.ofNullable(CustomStack.byItemStack(player.getInventory().getItemInMainHand()))
                .map(CustomStack::getNamespacedID)
                .filter(COMMISSION_BOARD_ITEM_ID::equals)
                .isPresent();
    }

    @Override public boolean canBreakBlock(Player player, Block block) { return false; }
    @Override public boolean canOpenContainer(Player player, Container container) { return true; }
    @Override public boolean canDamagePassiveEntity(Player player, LivingEntity entity) { return true; }
    @Override public boolean canHostileDamagePlayer(Player player, Entity attacker) { return true; }
    @Override public boolean canUseBucket(Player player, Block block) { return false; }
    @Override public boolean canPlayerIgnite(Player player, Block block) { return false; }
    @Override public boolean canNaturallyIgnite(Block block, BlockIgniteEvent.IgniteCause cause) { return false; }
    @Override public boolean canUseRedstone(Player player, Block block) { return true; }
    @Override public boolean canFishEntity(Player player, Entity entity) { return true; }
    @Override public boolean canSaddleEntity(Player player, LivingEntity entity) { return true; }
    @Override public boolean canMountEntity(Player player, Entity mount) { return true; }
    @Override public boolean canEnterVehicle(Player player, Vehicle vehicle) { return true; }
    @Override public boolean canBreakVehicle(Player player, Vehicle vehicle) { return true; }
    @Override public boolean canBreakHanging(Player player, Hanging hanging) { return false; }
    @Override public boolean canEditItemFrame(Player player, ItemFrame frame, ItemFrameAction action) { return false; }
    @Override public boolean canExplosionAffect(Chunk chunk, Entity source, ExplosionCause cause) { return true; }
    @Override public boolean canLeashEntity(Player player, LivingEntity entity, LeashAction action) { return true; }
    @Override public boolean canShearEntity(Player player, LivingEntity entity) { return true; }
    @Override public boolean canBucketMob(Player player, LivingEntity entity) { return true; }
    @Override public boolean canNameEntity(Player player, LivingEntity entity, Component newName) { return false; }

    @Override
    public boolean canEditArmorStand(Player player, ArmorStand stand, ArmorStandAction action, EquipmentSlot slot,
                                     ItemStack playerItem, ItemStack standItem) {
        return true;
    }

    @Override public boolean canBreakArmorStand(Player player, ArmorStand stand) { return true; }
}



