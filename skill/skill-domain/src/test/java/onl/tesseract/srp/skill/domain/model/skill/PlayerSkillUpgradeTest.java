package onl.tesseract.srp.skill.domain.model.skill;

import onl.tesseract.srp.common.domain.model.PlayerId;
import onl.tesseract.srp.common.domain.model.enums.Quality;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class PlayerSkillUpgradeTest {

    private static final PlayerSkillUpgradeId ID =
            new PlayerSkillUpgradeId(new PlayerId(UUID.randomUUID()), new SkillName("forgeron"));

    @Test
    void initial_allowsOnlyPoorIngredients() {
        assertEquals(Quality.POOR, PlayerSkillUpgrade.initial(ID).maximumIngredientQuality());
    }

    @Test
    void upgradeMaximumIngredientQuality_movesToNextQuality() {
        PlayerSkillUpgrade upgraded = PlayerSkillUpgrade.initial(ID).upgradeMaximumIngredientQuality();

        assertEquals(Quality.POOR.next(), upgraded.maximumIngredientQuality());
        assertEquals(ID, upgraded.id());
    }

    @Test
    void upgradeMaximumIngredientQuality_atMaximum_returnsSameUpgrade() {
        PlayerSkillUpgrade maximum = new PlayerSkillUpgrade(ID, Quality.EXCEPTIONAL);

        assertSame(maximum, maximum.upgradeMaximumIngredientQuality());
    }
}
