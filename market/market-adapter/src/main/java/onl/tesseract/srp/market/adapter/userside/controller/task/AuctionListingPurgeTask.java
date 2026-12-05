package onl.tesseract.srp.market.adapter.userside.controller.task;

import onl.tesseract.srp.market.domain.port.userside.auction.AuctionListingPurgeService;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.springframework.stereotype.Component;

/**
 * Rend périodiquement les invendus à leur vendeur, dans sa boîte de retrait. La tâche est démarrée par
 * {@code MarketProvider} après l'initialisation des beans et s'exécute toutes les cinq minutes ; une annonce
 * expirée n'est déjà plus achetable entre deux passages.
 */
@Component
public class AuctionListingPurgeTask implements Runnable {
    private static final long PERIOD_TICKS = 20L * 60 * 5;

    private final AuctionListingPurgeService auctionListingPurgeService;
    private final Plugin plugin;

    public AuctionListingPurgeTask(AuctionListingPurgeService auctionListingPurgeService, Plugin plugin) {
        this.auctionListingPurgeService = auctionListingPurgeService;
        this.plugin = plugin;
    }

    /** Programme une première purge dès le démarrage, pour les annonces expirées pendant l'arrêt du serveur. */
    public void start() {
        Bukkit.getScheduler().runTaskTimer(plugin, this, 1L, PERIOD_TICKS);
    }

    @Override
    public void run() {
        auctionListingPurgeService.purgeEndedListings();
    }
}
