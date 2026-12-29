package onl.tesseract.srp.market.domain.model.shop;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ShopLimitTest {

    @Test
    void constructor_rejectsANegativeLimit() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new ShopLimit(-1));
    }
}
