package onl.tesseract.srp.commission.domain.model.commission;

import onl.tesseract.srp.common.domain.model.enums.Quality;
import onl.tesseract.srp.common.domain.model.item.MaterialName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CommissionItemTest {

    private static final MaterialName WOOD = new MaterialName("BOIS");
    private static final MaterialName STONE = new MaterialName("PIERRE");

    @Test
    void constructor_throwsWhenTheMaterialNameIsMissing() {
        // when / then
        assertThrows(NullPointerException.class, () -> new CommissionItem(null, Quality.NORMAL));
    }

    @Test
    void constructor_throwsWhenTheQualityIsMissing() {
        // when / then
        assertThrows(NullPointerException.class, () -> new CommissionItem(WOOD, null));
    }

    @Test
    void equals_isTrueForTheSameMaterialAndQuality() {
        // when / then
        assertEquals(new CommissionItem(WOOD, Quality.GOOD), new CommissionItem(new MaterialName("BOIS"), Quality.GOOD));
    }

    @Test
    void equals_isFalseWhenTheMaterialOrTheQualityDiffers() {
        // given
        CommissionItem goodWood = new CommissionItem(WOOD, Quality.GOOD);

        // when / then
        assertNotEquals(goodWood, new CommissionItem(STONE, Quality.GOOD));
        assertNotEquals(goodWood, new CommissionItem(WOOD, Quality.NORMAL));
    }
}
