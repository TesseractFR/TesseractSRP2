package onl.tesseract.srp.common.domain.model;

import onl.tesseract.srp.common.domain.model.world.WorldName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValueObjectValidationTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void worldName_rejectsNullOrEmptyValue(String value) {
        // given / when / then
        assertThrows(IllegalArgumentException.class, () -> new WorldName(value));
    }

    @Test
    void worldName_keepsValidValue() {
        // given
        String value = "elysea";

        // when
        WorldName worldName = new WorldName(value);

        // then
        assertEquals(value, worldName.value());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void itemTag_rejectsNullOrEmptyValue(String value) {
        // given / when / then
        assertThrows(IllegalArgumentException.class, () -> new ItemTag(value));
    }

    @Test
    void itemTag_keepsValidValue() {
        // given
        String value = "tesseract:steel";

        // when
        ItemTag itemTag = new ItemTag(value);

        // then
        assertEquals(value, itemTag.value());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void chunkCoord_rejectsNullOrEmptyWorld(String world) {
        // given / when / then
        assertThrows(IllegalArgumentException.class, () -> new ChunkCoord(1, 2, world));
    }

    @Test
    void chunkCoord_keepsValidValues() {
        // given / when
        ChunkCoord chunkCoord = new ChunkCoord(1, 2, "elysea");

        // then
        assertEquals(1, chunkCoord.x());
        assertEquals(2, chunkCoord.z());
        assertEquals("elysea", chunkCoord.world());
    }

    @Test
    void coordinate_rejectsNullChunkCoord() {
        // given / when / then
        assertThrows(IllegalArgumentException.class, () -> new Coordinate(1.5, 64, -3.5, null));
    }

    @Test
    void coordinate_keepsValidValues() {
        // given
        ChunkCoord chunkCoord = new ChunkCoord(0, -1, "elysea");

        // when
        Coordinate coordinate = new Coordinate(1.5, 64, -3.5, chunkCoord);

        // then
        assertEquals(1.5, coordinate.x());
        assertEquals(64, coordinate.y());
        assertEquals(-3.5, coordinate.z());
        assertEquals(chunkCoord, coordinate.chunkCoord());
    }
}
