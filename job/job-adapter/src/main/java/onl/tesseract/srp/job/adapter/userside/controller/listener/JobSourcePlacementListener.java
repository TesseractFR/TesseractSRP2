package onl.tesseract.srp.job.adapter.userside.controller.listener;

import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.srp.common.domain.model.world.WorldName;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceName;
import onl.tesseract.srp.job.domain.model.source.SourceType;
import onl.tesseract.srp.job.domain.port.userside.JobSourcePlacementService;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.springframework.stereotype.Component;

import static net.kyori.adventure.text.Component.text;

/** Empêche de poser un bloc source de métier dans un monde ressource. */
@Component
public class JobSourcePlacementListener implements Listener {

    private final JobSourcePlacementService jobSourcePlacementService;

    public JobSourcePlacementListener(JobSourcePlacementService jobSourcePlacementService) {
        this.jobSourcePlacementService = jobSourcePlacementService;
    }

    /** Planter une culture reste permis : elle ne donne rien avant d'être mûre ({@link JobBlockBreakListener}). */
    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Material material = event.getBlockPlaced().getType();
        if (Tag.CROPS.isTagged(material)) {
            return;
        }
        Source source = new Source(new SourceName(material.name()), SourceType.BLOCK);
        WorldName worldName = new WorldName(event.getBlockPlaced().getWorld().getName());
        if (!jobSourcePlacementService.canPlaceSource(source, worldName)) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(text("Tu ne peux pas poser ce bloc dans un monde ressource.", NamedTextColor.RED));
        }
    }
}
