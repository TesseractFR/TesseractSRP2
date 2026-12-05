package onl.tesseract.srp.job.domain.model.talent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TalentNameTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void constructor_rejectsBlankValue(String value) {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> new TalentName(value));
    }

    @Test
    void constructor_keepsValidValue() {
        // given
        String value = "MINEUR_POUSSIERE_DE_FER_UNLOCK";

        // when
        TalentName talentName = new TalentName(value);

        // then
        assertEquals(value, talentName.value());
    }
}
