package onl.tesseract.srp.market.domain.model.auction;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ListingLimitTest {

    @Test
    void constructor_rejectsANegativeLimit() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new ListingLimit(-1));
    }
}
