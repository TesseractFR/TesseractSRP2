package onl.tesseract.srp.market.domain.model.auction;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class SellerGradeTest {

    @Test
    void constructor_rejectsABlankName() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new SellerGrade(" "));
    }
}
