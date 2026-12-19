package onl.tesseract.srp.job.adapter.userside.controller.listener;

import onl.tesseract.srp.job.domain.model.source.SourceName;
import onl.tesseract.srp.common.adapter.mapper.CoordinateMapper;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceType;
import onl.tesseract.srp.job.domain.port.userside.JobHarvestService;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.springframework.stereotype.Component;

@Component
public class JobBlockBreakListener implements Listener {

    private final JobHarvestService jobHarvestService;

    public JobBlockBreakListener(JobHarvestService jobHarvestService) {
        this.jobHarvestService = jobHarvestService;
    }

    /**
     * Passe après tous les autres listeners : une casse refusée par une protection ne donne ni butin ni XP.
     * Une culture pas mûre non plus, sinon il suffirait de la planter et de la casser en boucle.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (isImmatureCrop(block)) {
            return;
        }
        jobHarvestService.process(new PlayerId(event.getPlayer().getUniqueId()),
                new Source(new SourceName(block.getType().name()), SourceType.BLOCK),
                CoordinateMapper.toCoordinate(block.getLocation().toCenterLocation()));
    }

    /** D'autres plantes ont un âge sans jamais « mûrir » (algue, canne à sucre) : seules les cultures sont concernées. */
    private static boolean isImmatureCrop(Block block) {
        return Tag.CROPS.isTagged(block.getType())
                && block.getBlockData() instanceof Ageable crop
                && crop.getAge() < crop.getMaximumAge();
    }
}
