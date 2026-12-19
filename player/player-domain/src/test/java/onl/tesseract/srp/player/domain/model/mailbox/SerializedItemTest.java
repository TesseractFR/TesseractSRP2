package onl.tesseract.srp.player.domain.model.mailbox;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class SerializedItemTest {

    @Test
    void constructor_throwsWhenTheItemIsBlank() {
        assertThrows(IllegalArgumentException.class, () -> new SerializedItem(" "));
    }
}
