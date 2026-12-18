package onl.tesseract.srp.job.adapter.userside.controller.listener;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import onl.tesseract.srp.common.adapter.SrpChatFormats;
import onl.tesseract.srp.job.domain.model.Job;
import onl.tesseract.srp.job.domain.model.event.JobLevelUpEvent;
import onl.tesseract.srp.job.domain.port.userside.JobCatalogService;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.springframework.context.event.EventListener;

import java.util.Optional;

/** Annonce au joueur, par un message et un son, qu'il est monté de niveau dans un métier. */
@org.springframework.stereotype.Component
public class JobLevelUpListener {

    private final JobCatalogService jobCatalogService;

    public JobLevelUpListener(JobCatalogService jobCatalogService) {
        this.jobCatalogService = jobCatalogService;
    }

    @EventListener
    public void onLevelUp(JobLevelUpEvent event) {
        Optional.ofNullable(Bukkit.getPlayer(event.playerId().value())).ifPresent(player ->
                jobCatalogService.findLoadedJob(event.jobName()).ifPresent(job -> announce(player, job, event)));
    }

    private void announce(Player player, Job job, JobLevelUpEvent event) {
        int talentPoints = event.availableTalentPoints().value();
        player.sendMessage(SrpChatFormats.JOBS_CHAT_SUCCESS
                .append(Component.text("Tu passes au niveau "))
                .append(Component.text(event.level().value(), NamedTextColor.GOLD))
                .append(Component.text(" du métier " + job.jobDisplayName().value() + " ! Tu as "))
                .append(Component.text(talentPoints, NamedTextColor.GOLD))
                .append(Component.text(talentPoints > 1 ? " points" : " point"))
                .append(Component.text(" de talent à dépenser.")));
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
    }
}
