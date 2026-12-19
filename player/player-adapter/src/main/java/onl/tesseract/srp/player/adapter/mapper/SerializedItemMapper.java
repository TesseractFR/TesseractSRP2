package onl.tesseract.srp.player.adapter.mapper;

import onl.tesseract.srp.player.domain.model.mailbox.SerializedItem;
import org.bukkit.inventory.ItemStack;

import java.util.Base64;

/**
 * Conversion entre une pile Bukkit et l'item sérialisé du domaine. Toutes les données de la pile sont gardées, et Paper
 * met à jour les items enregistrés avec une ancienne version de Minecraft.
 */
public final class SerializedItemMapper {

    private SerializedItemMapper() {
    }

    public static SerializedItem toDomain(ItemStack stack) {
        return new SerializedItem(Base64.getEncoder().encodeToString(stack.serializeAsBytes()));
    }

    public static ItemStack toItemStack(SerializedItem item) {
        return ItemStack.deserializeBytes(Base64.getDecoder().decode(item.value()));
    }
}
