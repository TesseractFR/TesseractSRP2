package onl.tesseract.srp.market.domain.model.shop;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ShopOwnerRankTest {

    @Test
    void constructor_rejectsABlankName() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new ShopOwnerRank(" "));
    }
}
