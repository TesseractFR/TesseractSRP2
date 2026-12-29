package onl.tesseract.srp.market.domain.model.shop;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopQuotaTest {

    @Test
    void isReached_isFalseBelowTheLimit() {
        assertFalse(new ShopQuota(1, 2).isReached());
    }

    @Test
    void isReached_isTrueAtTheLimit() {
        assertTrue(new ShopQuota(2, 2).isReached());
    }

    @Test
    void constructor_rejectsNegativeNumbers() {
        assertThrows(IllegalArgumentException.class, () -> new ShopQuota(-1, 2));
        assertThrows(IllegalArgumentException.class, () -> new ShopQuota(1, -2));
    }
}
