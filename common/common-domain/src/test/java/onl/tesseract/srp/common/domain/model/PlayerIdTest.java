package onl.tesseract.srp.common.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlayerIdTest {

    @Test
    void constructor_rejectsNullValue() {
        // given
        UUID value = null;

        // when / then
        assertThrows(IllegalArgumentException.class, () -> new PlayerId(value));
    }

    @Test
    void constructor_keepsValidValue() {
        // given
        UUID value = UUID.randomUUID();

        // when
        PlayerId playerId = new PlayerId(value);

        // then
        assertEquals(value, playerId.value());
    }
}
