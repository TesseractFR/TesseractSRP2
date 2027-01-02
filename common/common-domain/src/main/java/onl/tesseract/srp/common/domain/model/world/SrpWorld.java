package onl.tesseract.srp.common.domain.model.world;

import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

@Getter
public enum SrpWorld{

    Elysea("Elyséa", new WorldName("elysea"), false),
    Aeris("Aeris", new WorldName("aeris"), false),
    Anterra("Anterra", new WorldName("anterra"),  true),
    Helya("Helya", new WorldName("helya"),  true),
    Nemesis("Némesis", new WorldName("nemesis"),  true),
    Novaterra("Novaterra", new WorldName("novaterra"), false),
    Infera("Infera", new WorldName("infera"), false),
    Oblivia("Oblivia", new WorldName("oblivia"), false),
    ;

    private final String displayName;
    private final WorldName bukkitName;
    private final boolean resourceWorld;

    SrpWorld(
            String displayName,
            WorldName bukkitName,
            boolean resourceWorld
    ){
        this.displayName = displayName;
        this.bukkitName = bukkitName;
        this.resourceWorld = resourceWorld;
    }

    /**
     * Cherche le monde SRP qui porte ce nom de monde Bukkit.
     *
     * @return {@link Optional#empty()} si aucun monde SRP ne correspond (monde hors SRP)
     */
    public static Optional<SrpWorld> findByWorldName(WorldName worldName) {
        return Arrays.stream(values())
                .filter(srpWorld -> srpWorld.bukkitName.equals(worldName))
                .findFirst();
    }
}
