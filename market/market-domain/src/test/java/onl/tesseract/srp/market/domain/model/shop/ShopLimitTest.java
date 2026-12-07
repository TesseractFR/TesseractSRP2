package onl.tesseract.srp.market.domain.model.shop;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopLimitTest {

    @Test
    void constructor_rejectsANegativeLimit() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new ShopLimit(-1));
    }

    @Test
    void isAboveThan_isTrueOnlyForAStrictlyGreaterLimit() {
        // given
        ShopLimit limit = new ShopLimit(2);

        // when / then
        assertTrue(limit.isAboveThan(new ShopLimit(1)));
        assertFalse(limit.isAboveThan(new ShopLimit(2)));
    }

    @Test
    void isAboveThan_isNeverTrueWithoutAnyShopAllowed() {
        // when / then
        assertFalse(ShopLimit.NONE.isAboveThan(ShopLimit.NONE));
    }
}
