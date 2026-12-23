package onl.tesseract.srp.mail.domain.model.attachment;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ItemSnapshotTest {

    @Test
    void constructor_throwsWhenTheDataIsEmpty() {
        // given
        byte[] emptyData = new byte[0];

        // when / then
        assertThrows(IllegalArgumentException.class, () -> new ItemSnapshot(emptyData));
    }

    @Test
    void equals_comparesTheContentOfTheData() {
        // given
        ItemSnapshot snapshot = new ItemSnapshot(new byte[]{1, 2});

        // when / then
        assertEquals(new ItemSnapshot(new byte[]{1, 2}), snapshot);
        assertEquals(new ItemSnapshot(new byte[]{1, 2}).hashCode(), snapshot.hashCode());
        assertNotEquals(new ItemSnapshot(new byte[]{2, 1}), snapshot);
    }

    @Test
    void data_isProtectedFromLaterChanges() {
        // given
        byte[] data = {1, 2};
        ItemSnapshot snapshot = new ItemSnapshot(data);

        // when
        data[0] = 9;
        snapshot.data()[1] = 9;

        // then
        assertArrayEquals(new byte[]{1, 2}, snapshot.data());
    }

    @Test
    void toString_givesTheSizeWithoutTheData() {
        // when / then
        assertEquals("ItemSnapshot[2 octets]", new ItemSnapshot(new byte[]{1, 2}).toString());
    }
}
