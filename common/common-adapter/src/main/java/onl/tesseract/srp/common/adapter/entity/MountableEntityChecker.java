package onl.tesseract.srp.common.adapter.entity;

import org.bukkit.entity.Camel;
import org.bukkit.entity.Donkey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Mule;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Strider;

/** Reconnaît les montures vivantes : les entités qu'un joueur peut seller et monter. */
public final class MountableEntityChecker {

    private MountableEntityChecker() {
    }

    /**
     * Indique si l'entité est une monture vivante, qu'un joueur peut seller et monter.
     *
     * @param entity entité à tester
     * @return {@code true} pour un cochon, un arpenteur, un cheval, un âne, une mule ou un dromadaire
     */
    public static boolean isMountable(Entity entity) {
        return entity instanceof Pig || entity instanceof Strider
                || entity instanceof Horse || entity instanceof Donkey
                || entity instanceof Mule || entity instanceof Camel;
    }
}
