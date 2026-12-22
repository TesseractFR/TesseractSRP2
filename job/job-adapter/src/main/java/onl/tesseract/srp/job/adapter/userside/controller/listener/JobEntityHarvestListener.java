package onl.tesseract.srp.job.adapter.userside.controller.listener;

import onl.tesseract.srp.common.adapter.mapper.CoordinateMapper;
import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.job.domain.model.source.Source;
import onl.tesseract.srp.job.domain.model.source.SourceName;
import onl.tesseract.srp.job.domain.model.source.SourceType;
import onl.tesseract.srp.job.domain.port.userside.JobHarvestService;
import onl.tesseract.srp.job.domain.port.userside.JobMilkingService;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class JobEntityHarvestListener implements Listener {

    private final JobHarvestService jobHarvestService;
    private final JobMilkingService jobMilkingService;

    public JobEntityHarvestListener(JobHarvestService jobHarvestService, JobMilkingService jobMilkingService) {
        this.jobHarvestService = jobHarvestService;
        this.jobMilkingService = jobMilkingService;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onKill(EntityDeathEvent event) {
        LivingEntity mob = event.getEntity();
        if (mob instanceof Sheep sheep && sheep.isSheared()) {
            return;
        }
        Optional.ofNullable(mob.getKiller())
                .ifPresent(killer -> harvest(killer, SourceType.KILL, mob.getType().name(), mob.getLocation()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShear(PlayerShearEntityEvent event) {
        Entity animal = event.getEntity();
        harvest(event.getPlayer(), SourceType.SHEAR, animal.getType().name(), animal.getLocation());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        // CAUGHT_ENTITY est aussi déclenché par un objet au sol ramené avec la canne
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH && event.getCaught() instanceof Item caught) {
            Player player = event.getPlayer();
            harvest(player, SourceType.FISH, caught.getItemStack().getType().name(), player.getLocation());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMilk(PlayerBucketFillEvent event) {
        // L'événement ne donne pas l'animal trait : la source est le seau de lait
        Player player = event.getPlayer();
        Optional.ofNullable(event.getItemStack())
                .filter(bucket -> bucket.getType() == Material.MILK_BUCKET)
                .ifPresent(bucket -> jobMilkingService.process(new PlayerId(player.getUniqueId()),
                        new Source(new SourceName(bucket.getType().name()), SourceType.MILK),
                        CoordinateMapper.toCoordinate(player.getLocation())));
    }

    private void harvest(Player player, SourceType type, String sourceName, Location location) {
        jobHarvestService.process(new PlayerId(player.getUniqueId()), new Source(new SourceName(sourceName), type),
                CoordinateMapper.toCoordinate(location));
    }
}
