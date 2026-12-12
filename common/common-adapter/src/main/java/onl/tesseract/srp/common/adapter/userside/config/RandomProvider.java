package onl.tesseract.srp.common.adapter.userside.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Random;

/**
 * Fournit le générateur aléatoire partagé par les services du domaine (tirages de loot, de qualité…).
 * <p>
 * L'injecter plutôt que de créer un {@code new Random()} dans chaque service permet aux tests
 * d'en fournir un dont les tirages sont connus.
 */
@Configuration
public class RandomProvider {

    @Bean
    public Random random() {
        return new Random();
    }
}
