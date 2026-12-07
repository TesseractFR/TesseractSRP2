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
    void isReachedBy_isTrueOnceTheOwnerHasAsManyShopsAsTheLimit() {
        // given
        ShopLimit limit = new ShopLimit(2);

        // when / then
        assertFalse(limit.isReachedBy(1));
        assertTrue(limit.isReachedBy(2));
    }

    @Test
    void isReachedBy_isAlwaysTrueWithoutAnyShopAllowed() {
        // when / then
        assertTrue(ShopLimit.NONE.isReachedBy(0));
    }
}
