package onl.tesseract.srp.market.adapter.userside.controller.display;

import lombok.Getter;
import org.bukkit.Material;

import java.util.Arrays;
import java.util.Optional;

/**
 * Bois de la pancarte d'un shop, que son propriétaire choisit. Sur un bois sombre, le texte de la pancarte passe en
 * couleurs claires pour rester lisible.
 */
@Getter
public enum SignWood {
    OAK("Chêne", Material.OAK_WALL_SIGN, false),
    BIRCH("Bouleau", Material.BIRCH_WALL_SIGN, false),
    JUNGLE("Acajou", Material.JUNGLE_WALL_SIGN, false),
    ACACIA("Acacia", Material.ACACIA_WALL_SIGN, false),
    CHERRY("Cerisier", Material.CHERRY_WALL_SIGN, false),
    PALE_OAK("Chêne pâle", Material.PALE_OAK_WALL_SIGN, false),
    BAMBOO("Bambou", Material.BAMBOO_WALL_SIGN, false),
    SPRUCE("Sapin", Material.SPRUCE_WALL_SIGN, true),
    DARK_OAK("Chêne noir", Material.DARK_OAK_WALL_SIGN, true),
    MANGROVE("Palétuvier", Material.MANGROVE_WALL_SIGN, true),
    CRIMSON("Carmin", Material.CRIMSON_WALL_SIGN, true),
    WARPED("Biscornu", Material.WARPED_WALL_SIGN, true);

    private final String label;
    private final Material wallSign;
    /**
     * @return {@code true} si le bois est sombre : le texte de la pancarte s'écrit en clair
     */
    private final boolean dark;

    SignWood(String label, Material wallSign, boolean dark) {
        this.label = label;
        this.wallSign = wallSign;
        this.dark = dark;
    }

    /** @return le bois de cette pancarte murale, ou {@link Optional#empty()} si le bloc n'en est pas une */
    public static Optional<SignWood> findByWallSign(Material material) {
        return Arrays.stream(values()).filter(wood -> wood.wallSign == material).findFirst();
    }

}
