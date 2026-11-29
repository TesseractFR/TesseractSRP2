package onl.tesseract.srp.common.adapter.utils;

import org.bukkit.entity.*;

/**
 * Règles sur les entités Bukkit.
 */
public final class EntityUtils {
    private EntityUtils() {
    }

    /**
     * Indique si l'entité peut recevoir une selle.
     */
    public static boolean isSaddlable(Entity entity) {
        return entity instanceof Pig || entity instanceof Strider
            || entity instanceof Horse || entity instanceof Donkey
            || entity instanceof Mule || entity instanceof Camel;
    }

    /**
     * Indique si l'entité est une monture vivante, sur laquelle un joueur peut monter.
     */
    public static boolean isLivingMount(Entity entity) {
        return entity instanceof Horse || entity instanceof Donkey
            || entity instanceof Mule || entity instanceof Camel
            || entity instanceof Pig || entity instanceof Strider;
    }
}

