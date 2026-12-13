package onl.tesseract.srp;

import com.github.benmanes.caffeine.cache.Caffeine;
import onl.tesseract.srp.territory.adapter.serverside.cache.TerritoryCacheNames;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager =
                new CaffeineCacheManager();

        cacheManager.registerCustomCache(
                "playerJobProgression",
                Caffeine.newBuilder()
                        .maximumSize(10_000)
                        .expireAfterWrite(Duration.ofMinutes(10))
                        .build()
        );

        cacheManager.registerCustomCache(
                TerritoryCacheNames.CHUNK,
                Caffeine.newBuilder()
                        .maximumSize(5000)
                        .expireAfterAccess(Duration.ofMinutes(10))
                        .build()
        );

        cacheManager.registerCustomCache(
                TerritoryCacheNames.GUILD,
                Caffeine.newBuilder()
                        .maximumSize(100)
                        .expireAfterAccess(Duration.ofMinutes(10))
                        .build()
        );

        cacheManager.registerCustomCache(
                TerritoryCacheNames.CAMPEMENT,
                Caffeine.newBuilder()
                        .maximumSize(100)
                        .expireAfterAccess(Duration.ofMinutes(10))
                        .build()
        );

        cacheManager.registerCustomCache(
                TerritoryCacheNames.GUILD_ID_BY_MEMBER,
                Caffeine.newBuilder()
                        .maximumSize(100)
                        .expireAfterAccess(Duration.ofMinutes(10))
                        .build()
        );

        return cacheManager;
    }
}