package onl.tesseract.srp.common.domain.model.item;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MaterialNameTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void constructor_rejectsNullEmptyOrBlankValue(String value) {
        // given / when / then
        assertThrows(IllegalArgumentException.class, () -> new MaterialName(value));
    }

    @Test
    void constructor_keepsValidValue() {
        // given
        String value = "STEEL";

        // when
        MaterialName materialName = new MaterialName(value);

        // then
        assertEquals(value, materialName.value());
    }
}
