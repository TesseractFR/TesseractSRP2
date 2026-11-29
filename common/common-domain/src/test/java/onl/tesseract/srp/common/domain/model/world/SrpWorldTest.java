package onl.tesseract.srp.common.domain.model.world;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SrpWorldTest {

    @Test
    void findByWorldName_returnsMatchingWorld() {
        // given
        WorldName worldName = new WorldName("guildworld");

        // when
        Optional<SrpWorld> world = SrpWorld.findByWorldName(worldName);

        // then
        assertEquals(Optional.of(SrpWorld.GuildWorld), world);
    }

    @Test
    void findByWorldName_returnsEmptyForUnknownWorld() {
        // given
        WorldName worldName = new WorldName("world_nether");

        // when
        Optional<SrpWorld> world = SrpWorld.findByWorldName(worldName);

        // then
        assertTrue(world.isEmpty());
    }

    @Test
    void isResourceWorld_isTrueForResourceWorlds() {
        // given
        SrpWorld resourceWorld = SrpWorld.Anterra;
        SrpWorld hubWorld = SrpWorld.Elysea;

        // when
        boolean anterraIsResourceWorld = resourceWorld.isResourceWorld();
        boolean elyseaIsResourceWorld = hubWorld.isResourceWorld();

        // then
        assertTrue(anterraIsResourceWorld);
        assertFalse(elyseaIsResourceWorld);
    }
}
