package onl.tesseract.srp.market.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class PlayerGradeTest {

    @Test
    void constructor_rejectsABlankName() {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new PlayerGrade(" "));
    }
}
