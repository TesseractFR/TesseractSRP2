package onl.tesseract.srp.skill.domain.model.skill;

import lombok.NonNull;
import onl.tesseract.srp.common.domain.model.enums.Quality;

/**
 * Améliorations d'un joueur dans un skill : qualité maximale des ingrédients qu'il peut utiliser.
 *
 * @param id                       le joueur et le skill
 * @param maximumIngredientQuality la qualité maximale des ingrédients
 */
public record PlayerSkillUpgrade(@NonNull PlayerSkillUpgradeId id, @NonNull Quality maximumIngredientQuality) {

    /**
     * Améliorations d'un joueur qui n'a encore rien amélioré : ingrédients de qualité médiocre seulement.
     */
    public static PlayerSkillUpgrade initial(@NonNull PlayerSkillUpgradeId id) {
        return new PlayerSkillUpgrade(id, Quality.POOR);
    }

    /**
     * @return les améliorations avec la qualité d'ingrédient suivante, inchangées au maximum
     */
    public PlayerSkillUpgrade upgradeMaximumIngredientQuality() {
        if (maximumIngredientQuality == Quality.EXCEPTIONAL) {
            return this;
        }
        return new PlayerSkillUpgrade(id, maximumIngredientQuality.next());
    }
}
